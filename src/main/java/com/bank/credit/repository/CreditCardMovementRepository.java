package com.bank.credit.repository;

import com.bank.credit.model.CreditCardMovement;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

/**
 * Reactive repository for credit card movements.
 */
@Repository
public interface CreditCardMovementRepository extends ReactiveMongoRepository<CreditCardMovement, String> {

    Flux<CreditCardMovement> findByCreditCardIdOrderByOccurredAtDesc(String creditCardId);

    Flux<CreditCardMovement> findByCustomerIdOrderByOccurredAtDesc(String customerId);

    Flux<CreditCardMovement> findByOccurredAtGreaterThanEqualAndOccurredAtLessThan(
            java.time.Instant from, java.time.Instant to);
}
