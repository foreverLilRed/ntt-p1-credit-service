package com.bank.credit.repository;

import com.bank.credit.model.CreditCardMovement;
import reactor.core.publisher.Flux;

import java.time.Instant;

/**
 * Custom Spring Data operations for range queries on the same field
 * (e.g. {@code occurredAt} with $gte + $lt).
 */
public interface CreditCardMovementRepositoryCustom {

    /**
     * Lists movements whose {@code occurredAt} falls in the range [from, to).
     */
    Flux<CreditCardMovement> findInRange(Instant from, Instant to);
}
