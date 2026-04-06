package com.zw.clientportal.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zw.clientportal.domain.Direction;
import com.zw.clientportal.domain.LedgerEntry;
import com.zw.clientportal.domain.LedgerEntryType;
import com.zw.clientportal.domain.SupportedCurrency;
import com.zw.clientportal.domain.Wallet;
import com.zw.clientportal.domain.WalletBalance;
import com.zw.clientportal.domain.WalletStatus;
import com.zw.clientportal.repository.LedgerEntryRepository;
import com.zw.clientportal.repository.WalletBalanceRepository;
import com.zw.clientportal.repository.WalletRepository;
import com.zw.clientportal.service.dto.WalletPaymentEvent;
import java.math.BigDecimal;
import java.time.Instant;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

/**
 * Consumes wallet payment events from Kafka and persists them as
 * {@link LedgerEntry} records, keeping {@link WalletBalance} in sync.
 *
 * <p>Topics:
 * <ul>
 *   <li>{@code wallet-deposits} — inbound credit transfer; credits the receiver's wallet.</li>
 *   <li>{@code wallet-credits} — outbound transfer confirmed; debits the sender's wallet.</li>
 * </ul>
 *
 * <p>Idempotency: the ISO 20022 {@code MsgId} is stored as the
 * {@code idempotency_key} (prefixed by topic), so replayed messages are silently
 * dropped without producing duplicate ledger rows.
 */
@Service
public class WalletKafkaConsumerService {

    private static final Logger LOG = LoggerFactory.getLogger(WalletKafkaConsumerService.class);

    private final WalletRepository walletRepository;
    private final WalletBalanceRepository walletBalanceRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final BalanceEncryptionService encryptionService;
    private final ObjectMapper objectMapper;
    private final TransactionalOperator transactionalOperator;

    public WalletKafkaConsumerService(
        WalletRepository walletRepository,
        WalletBalanceRepository walletBalanceRepository,
        LedgerEntryRepository ledgerEntryRepository,
        BalanceEncryptionService encryptionService,
        ObjectMapper objectMapper,
        TransactionalOperator transactionalOperator
    ) {
        this.walletRepository = walletRepository;
        this.walletBalanceRepository = walletBalanceRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.encryptionService = encryptionService;
        this.objectMapper = objectMapper;
        this.transactionalOperator = transactionalOperator;
    }

    // -------------------------------------------------------------------------
    // Listeners
    // -------------------------------------------------------------------------

    @KafkaListener(topics = "wallet-deposits", groupId = "client-portal-wallet-service")
    public void onDeposit(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            WalletPaymentEvent event = objectMapper.readValue(record.value(), WalletPaymentEvent.class);
            String idempotencyKey = "DEP:" + event.messageId();
            String phoneNumber = normalizePhone(event.receiverAccount());

            processEntry(phoneNumber, event, LedgerEntryType.DEPOSIT, Direction.CREDIT, idempotencyKey).block();
            ack.acknowledge();
        } catch (Exception e) {
            LOG.error("Failed to process wallet-deposits record key={}: {}", record.key(), e.getMessage(), e);
            // Do not ack — Kafka will redeliver
        }
    }

    @KafkaListener(topics = "wallet-credits", groupId = "client-portal-wallet-service")
    public void onCredit(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            WalletPaymentEvent event = objectMapper.readValue(record.value(), WalletPaymentEvent.class);
            String idempotencyKey = "CRE:" + event.messageId();
            String phoneNumber = normalizePhone(event.senderAccount());

            processEntry(phoneNumber, event, LedgerEntryType.PAYMENT, Direction.DEBIT, idempotencyKey).block();
            ack.acknowledge();
        } catch (Exception e) {
            LOG.error("Failed to process wallet-credits record key={}: {}", record.key(), e.getMessage(), e);
        }
    }

    // -------------------------------------------------------------------------
    // Core processing
    // -------------------------------------------------------------------------

    private Mono<Void> processEntry(
        String phoneNumber,
        WalletPaymentEvent event,
        LedgerEntryType entryType,
        Direction direction,
        String idempotencyKey
    ) {
        SupportedCurrency currency;
        try {
            currency = SupportedCurrency.valueOf(event.currency());
        } catch (IllegalArgumentException e) {
            LOG.warn("Unsupported currency '{}' in messageId={} — skipping", event.currency(), event.messageId());
            return Mono.empty();
        }

        return ledgerEntryRepository
            .existsByIdempotencyKey(idempotencyKey)
            .flatMap(alreadyProcessed -> {
                if (alreadyProcessed) {
                    LOG.debug("Duplicate message idempotencyKey={} — skipping", idempotencyKey);
                    return Mono.empty();
                }
                return applyEntry(phoneNumber, event, entryType, direction, idempotencyKey, currency);
            });
    }

    private Mono<Void> applyEntry(
        String phoneNumber,
        WalletPaymentEvent event,
        LedgerEntryType entryType,
        Direction direction,
        String idempotencyKey,
        SupportedCurrency currency
    ) {
        return walletRepository
            .findById(phoneNumber)
            .switchIfEmpty(
                Mono.defer(() -> {
                    LOG.info("Auto-creating wallet for phone={} (messageId={})", phoneNumber, event.messageId());
                    return walletRepository.save(newWallet(phoneNumber));
                })
            )
            .filter(wallet -> {
                if (wallet.getStatus() != WalletStatus.ACTIVE) {
                    LOG.warn("Wallet {} is {} — skipping messageId={}", phoneNumber, wallet.getStatus(), event.messageId());
                    return false;
                }
                return true;
            })
            .flatMap(wallet ->
                walletBalanceRepository
                    .findByWalletPhoneNumberAndCurrency(phoneNumber, currency)
                    .defaultIfEmpty(emptyBalance(phoneNumber, currency))
                    .flatMap(balance -> {
                        BigDecimal current = encryptionService.decrypt(balance.getEncryptedCachedBalance());
                        BigDecimal newBalance = direction == Direction.CREDIT
                            ? current.add(event.amount())
                            : current.subtract(event.amount());

                        LedgerEntry entry = new LedgerEntry();
                        entry.setWalletPhoneNumber(phoneNumber);
                        entry.setCurrency(currency);
                        entry.setEntryType(entryType);
                        entry.setDirection(direction);
                        entry.setEncryptedAmount(encryptionService.encrypt(event.amount()));
                        entry.setEncryptedBalanceAfter(encryptionService.encrypt(newBalance));
                        entry.setIdempotencyKey(idempotencyKey);
                        entry.setReferenceId(truncate(event.messageId(), 64));
                        entry.setCreatedAt(Instant.now());

                        balance.setEncryptedCachedBalance(encryptionService.encrypt(newBalance));

                        return transactionalOperator.transactional(
                            ledgerEntryRepository
                                .save(entry)
                                .then(walletBalanceRepository.save(balance))
                                .doOnSuccess(b ->
                                    LOG.info(
                                        "Saved {} {} {} {} — wallet={} messageId={}",
                                        direction,
                                        entryType,
                                        event.amount(),
                                        currency,
                                        phoneNumber,
                                        event.messageId()
                                    )
                                )
                        );
                    })
            )
            .then();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Strips dashes from phone numbers that use the {@code +CC-number} format
     * so they conform to the E.164 pattern stored in the wallet table.
     */
    private String normalizePhone(String phone) {
        if (phone == null) return null;
        return phone.replace("-", "");
    }

    /**
     * Creates a new {@link com.zw.clientportal.domain.Wallet} for a phone number seen for the first
     * time in a payment event. The wallet starts ACTIVE so the event can be applied immediately.
     */
    private Wallet newWallet(String phoneNumber) {
        Wallet wallet = new Wallet();
        wallet.setPhoneNumber(phoneNumber);
        wallet.setStatus(WalletStatus.ACTIVE);
        wallet.setCreatedBy("kafka-consumer");
        wallet.setLastModifiedBy("kafka-consumer");
        return wallet;
    }

    /**
     * Returns a new zero-balance {@link WalletBalance} for {@code phone}/{@code currency}.
     * R2DBC will INSERT (not UPDATE) because {@code id} is null.
     */
    private WalletBalance emptyBalance(String phone, SupportedCurrency currency) {
        WalletBalance balance = new WalletBalance();
        balance.setWalletPhoneNumber(phone);
        balance.setCurrency(currency);
        balance.setEncryptedCachedBalance(encryptionService.encrypt(BigDecimal.ZERO));
        return balance;
    }

    private String truncate(String value, int max) {
        if (value == null) return null;
        return value.length() <= max ? value : value.substring(0, max);
    }
}
