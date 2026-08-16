package com.bank.credit.repository;

import com.bank.credit.model.CreditCardMovement;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

/**
 * Reactive repository for credit card movements.
 */
@Repository
public interface CreditCardMovementRepository
        extends ReactiveMongoRepository<CreditCardMovement, String>, CreditCardMovementRepositoryCustom {

    Flux<CreditCardMovement> findByCreditCardIdOrderByOccurredAtDesc(String creditCardId);

    Flux<CreditCardMovement> findByCustomerIdOrderByOccurredAtDesc(String customerId);
}
