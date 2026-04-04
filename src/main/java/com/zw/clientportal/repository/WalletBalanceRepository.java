package com.zw.clientportal.repository;

import com.zw.clientportal.domain.SupportedCurrency;
import com.zw.clientportal.domain.WalletBalance;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface WalletBalanceRepository extends ReactiveCrudRepository<WalletBalance, Long> {
    Flux<WalletBalance> findAllByWalletPhoneNumber(String walletPhoneNumber);

    Mono<WalletBalance> findByWalletPhoneNumberAndCurrency(String walletPhoneNumber, SupportedCurrency currency);
}
