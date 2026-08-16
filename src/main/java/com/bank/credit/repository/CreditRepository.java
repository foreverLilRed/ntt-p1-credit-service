package com.bank.credit.repository;

import com.bank.credit.model.Credit;
import com.bank.credit.model.CreditType;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive repository for loan credit documents.
 */
@Repository
public interface CreditRepository extends ReactiveMongoRepository<Credit, String> {

    Flux<Credit> findByCustomerId(String customerId);

    Mono<Long> countByCustomerIdAndCreditType(String customerId, CreditType creditType);
}
