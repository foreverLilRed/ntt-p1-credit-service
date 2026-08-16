package com.bank.credit.repository;

import com.bank.credit.model.CreditMovement;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

/**
 * Reactive repository for loan credit movements.
 */
@Repository
public interface CreditMovementRepository extends ReactiveMongoRepository<CreditMovement, String> {

    Flux<CreditMovement> findByCreditIdOrderByOccurredAtDesc(String creditId);

    Flux<CreditMovement> findByOccurredAtGreaterThanEqualAndOccurredAtLessThan(
            java.time.Instant from, java.time.Instant to);
}
