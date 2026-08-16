package com.bank.credit.repository;

import com.bank.credit.model.CreditMovement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import reactor.core.publisher.Flux;

import java.time.Instant;

/**
 * Spring Data implementation using {@link ReactiveMongoTemplate} so a range
 * over the same field is serialized as a single BSON document.
 */
@RequiredArgsConstructor
public class CreditMovementRepositoryCustomImpl implements CreditMovementRepositoryCustom {

    private final ReactiveMongoTemplate template;

    @Override
    public Flux<CreditMovement> findInRange(Instant from, Instant to) {
        Query query = Query.query(Criteria.where("occurredAt").gte(from).lt(to));
        return template.find(query, CreditMovement.class);
    }
}
