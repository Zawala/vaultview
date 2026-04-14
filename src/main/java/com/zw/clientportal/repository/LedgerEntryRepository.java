package com.zw.clientportal.repository;

import com.zw.clientportal.domain.LedgerEntry;
import com.zw.clientportal.domain.LedgerEntryType;
import com.zw.clientportal.domain.SupportedCurrency;
import java.time.Instant;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface LedgerEntryRepository extends ReactiveCrudRepository<LedgerEntry, Long> {
    Flux<LedgerEntry> findAllByWalletPhoneNumberAndCurrencyOrderByCreatedAtDesc(
        String walletPhoneNumber,
        SupportedCurrency currency,
        Pageable pageable
    );

    Mono<Boolean> existsByIdempotencyKey(String idempotencyKey);

    Mono<LedgerEntry> findByIdempotencyKey(String idempotencyKey);

    Flux<LedgerEntry> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Flux<LedgerEntry> findAllByWalletPhoneNumberOrderByCreatedAtDesc(String walletPhoneNumber, Pageable pageable);

    Mono<Long> countByWalletPhoneNumber(String walletPhoneNumber);

    Flux<LedgerEntry> findAllByCreatedAtGreaterThanEqual(Instant start);

    Mono<Long> countByEntryType(LedgerEntryType entryType);
}
