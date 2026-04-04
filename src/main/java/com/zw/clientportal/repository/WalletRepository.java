package com.zw.clientportal.repository;

import com.zw.clientportal.domain.Wallet;
import com.zw.clientportal.domain.WalletStatus;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface WalletRepository extends ReactiveCrudRepository<Wallet, String> {
    Flux<Wallet> findAllByStatus(WalletStatus status);
}
