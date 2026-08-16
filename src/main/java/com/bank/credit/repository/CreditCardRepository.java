package com.bank.credit.repository;

import com.bank.credit.model.CreditCard;
import com.bank.credit.model.CreditCardStatus;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

/**
 * Reactive repository for credit card documents.
 */
@Repository
public interface CreditCardRepository extends ReactiveMongoRepository<CreditCard, String> {

    Flux<CreditCard> findByCustomerId(String customerId);

    Flux<CreditCard> findByCustomerIdAndStatus(String customerId, CreditCardStatus status);
}
