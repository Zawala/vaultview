package com.zw.clientportal.web.rest;

import com.zw.clientportal.domain.LedgerEntry;
import com.zw.clientportal.repository.LedgerEntryRepository;
import com.zw.clientportal.repository.WalletRepository;
import com.zw.clientportal.service.BalanceEncryptionService;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST endpoint that exposes ledger entries to the client-portal UI.
 * Requires an authenticated JWT (see SecurityConfiguration — {@code /api/**} is protected).
 */
@RestController
@RequestMapping("/api/ledger")
public class LedgerEntryResource {

    private final LedgerEntryRepository ledgerEntryRepository;
    private final WalletRepository walletRepository;
    private final BalanceEncryptionService encryptionService;

    public LedgerEntryResource(
        LedgerEntryRepository ledgerEntryRepository,
        WalletRepository walletRepository,
        BalanceEncryptionService encryptionService
    ) {
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.walletRepository = walletRepository;
        this.encryptionService = encryptionService;
    }

    /**
     * {@code GET /api/ledger/recent} — returns the most-recent ledger entries.
     *
     * @param limit maximum number of entries to return (default 6, max 50)
     */
    @GetMapping("/recent")
    public Flux<LedgerEntryView> getRecent(@RequestParam(defaultValue = "6") int limit) {
        int safeLimit = Math.min(limit, 50);
        return ledgerEntryRepository
            .findAllByOrderByCreatedAtDesc(PageRequest.of(0, safeLimit))
            .flatMap(entry ->
                walletRepository
                    .findById(entry.getWalletPhoneNumber())
                    .map(wallet -> toView(entry, wallet.getStatus().name()))
                    .defaultIfEmpty(toView(entry, "UNKNOWN"))
            );
    }

    private LedgerEntryView toView(LedgerEntry entry, String walletStatus) {
        return new LedgerEntryView(
            entry.getId(),
            entry.getWalletPhoneNumber(),
            walletStatus,
            entry.getEntryType().name(),
            entry.getCurrency().name(),
            entry.getDirection().name(),
            entry.getReferenceId() != null ? entry.getReferenceId() : entry.getIdempotencyKey(),
            entry.getCreatedAt()
        );
    }

    /**
     * {@code GET /api/ledger/entries} — paginated ledger entries with decrypted amounts and
     * running-balance snapshot. Use for the Transactions and Ledger list views.
     */
    @GetMapping("/entries")
    public Flux<LedgerEntryDetail> getEntries(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ledgerEntryRepository
            .findAllByOrderByCreatedAtDesc(PageRequest.of(safePage, safeSize))
            .map(e -> {
                BigDecimal amount = decryptSafe(e.getEncryptedAmount());
                BigDecimal balanceAfter = decryptSafe(e.getEncryptedBalanceAfter());
                return new LedgerEntryDetail(
                    e.getId(),
                    e.getWalletPhoneNumber(),
                    e.getEntryType().name(),
                    e.getCurrency().name(),
                    e.getDirection().name(),
                    amount,
                    balanceAfter,
                    e.getReferenceId() != null ? e.getReferenceId() : e.getIdempotencyKey(),
                    e.getCreatedAt()
                );
            });
    }

    /** {@code GET /api/ledger/count} — total number of ledger entries for pagination. */
    @GetMapping("/count")
    public Mono<Long> count() {
        return ledgerEntryRepository.count();
    }

    /**
     * {@code GET /api/ledger/entries/wallet/{phoneNumber}} — paginated ledger entries for a
     * specific wallet, newest-first.
     */
    @GetMapping("/entries/wallet/{phoneNumber}")
    public Flux<LedgerEntryDetail> getEntriesForWallet(
        @org.springframework.web.bind.annotation.PathVariable String phoneNumber,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        return ledgerEntryRepository
            .findAllByWalletPhoneNumberOrderByCreatedAtDesc(phoneNumber, PageRequest.of(safePage, safeSize))
            .map(e -> {
                BigDecimal amount = decryptSafe(e.getEncryptedAmount());
                BigDecimal balanceAfter = decryptSafe(e.getEncryptedBalanceAfter());
                return new LedgerEntryDetail(
                    e.getId(),
                    e.getWalletPhoneNumber(),
                    e.getEntryType().name(),
                    e.getCurrency().name(),
                    e.getDirection().name(),
                    amount,
                    balanceAfter,
                    e.getReferenceId() != null ? e.getReferenceId() : e.getIdempotencyKey(),
                    e.getCreatedAt()
                );
            });
    }

    /** {@code GET /api/ledger/count/wallet/{phoneNumber}} — entry count for a specific wallet. */
    @GetMapping("/count/wallet/{phoneNumber}")
    public Mono<Long> countForWallet(@org.springframework.web.bind.annotation.PathVariable String phoneNumber) {
        return ledgerEntryRepository.countByWalletPhoneNumber(phoneNumber);
    }

    private BigDecimal decryptSafe(String encrypted) {
        try {
            return encryptionService.decrypt(encrypted);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    public record LedgerEntryDetail(
        Long id,
        String walletPhoneNumber,
        String entryType,
        String currency,
        String direction,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String referenceId,
        Instant createdAt
    ) {}

    public record LedgerEntryView(
        Long id,
        String walletPhoneNumber,
        String walletStatus,
        String entryType,
        String currency,
        String direction,
        String referenceId,
        Instant createdAt
    ) {}
}
