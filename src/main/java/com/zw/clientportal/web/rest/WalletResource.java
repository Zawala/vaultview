package com.zw.clientportal.web.rest;

import com.zw.clientportal.repository.WalletBalanceRepository;
import com.zw.clientportal.repository.WalletRepository;
import com.zw.clientportal.service.BalanceEncryptionService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST endpoint for wallet list views.
 * Decrypts cached balances per currency before returning them to the UI.
 */
@RestController
@RequestMapping("/api/wallets")
public class WalletResource {

    private final WalletRepository walletRepository;
    private final WalletBalanceRepository walletBalanceRepository;
    private final BalanceEncryptionService encryptionService;

    public WalletResource(
        WalletRepository walletRepository,
        WalletBalanceRepository walletBalanceRepository,
        BalanceEncryptionService encryptionService
    ) {
        this.walletRepository = walletRepository;
        this.walletBalanceRepository = walletBalanceRepository;
        this.encryptionService = encryptionService;
    }

    /** Returns all wallets with their per-currency balance summaries, newest-first. */
    @GetMapping
    public Flux<WalletView> listAll() {
        return walletRepository
            .findAll()
            .flatMap(wallet ->
                walletBalanceRepository
                    .findAllByWalletPhoneNumber(wallet.getPhoneNumber())
                    .map(b -> {
                        BigDecimal bal;
                        try {
                            bal = encryptionService.decrypt(b.getEncryptedCachedBalance());
                        } catch (Exception e) {
                            bal = BigDecimal.ZERO;
                        }
                        return new BalanceSummary(b.getCurrency().name(), bal);
                    })
                    .collectList()
                    .map(balances ->
                        new WalletView(
                            wallet.getPhoneNumber(),
                            wallet.getStatus().name(),
                            wallet.getVersion(),
                            wallet.getCreatedDate(),
                            wallet.getLastModifiedDate(),
                            wallet.getCreatedBy(),
                            balances
                        )
                    )
            );
    }

    /** Returns a single wallet by phone number with its balance summaries. */
    @GetMapping("/{phoneNumber}")
    public Mono<WalletView> getOne(@PathVariable String phoneNumber) {
        return walletRepository
            .findById(phoneNumber)
            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found")))
            .flatMap(wallet ->
                walletBalanceRepository
                    .findAllByWalletPhoneNumber(wallet.getPhoneNumber())
                    .map(b -> {
                        BigDecimal bal;
                        try {
                            bal = encryptionService.decrypt(b.getEncryptedCachedBalance());
                        } catch (Exception e) {
                            bal = BigDecimal.ZERO;
                        }
                        return new BalanceSummary(b.getCurrency().name(), bal);
                    })
                    .collectList()
                    .map(balances ->
                        new WalletView(
                            wallet.getPhoneNumber(),
                            wallet.getStatus().name(),
                            wallet.getVersion(),
                            wallet.getCreatedDate(),
                            wallet.getLastModifiedDate(),
                            wallet.getCreatedBy(),
                            balances
                        )
                    )
            );
    }

    public record BalanceSummary(String currency, BigDecimal balance) {}

    public record WalletView(
        String phoneNumber,
        String status,
        Long version,
        Instant createdDate,
        Instant lastModifiedDate,
        String createdBy,
        List<BalanceSummary> balances
    ) {}
}
