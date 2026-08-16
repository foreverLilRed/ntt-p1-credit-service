package com.bank.credit.service;

import com.bank.credit.event.DebtStatusChangedEvent;
import com.bank.credit.repository.CreditCardRepository;
import com.bank.credit.repository.CreditRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Publishes overdue-debt status to Redis and Kafka.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DebtStatusPublisher {

    public static final String TOPIC = "credit.debt-status-changed";

    private final CreditRepository creditRepository;
    private final CreditCardRepository creditCardRepository;
    private final DebtStatusStore debtStatusStore;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Recomputes overdue status for a customer and notifies subscribers.
     *
     * @param customerId customer
     * @return completion
     */
    public Mono<Void> publish(String customerId) {
        Instant now = Instant.now();
        Mono<Boolean> creditsOverdue = creditRepository.findByCustomerId(customerId)
                .any(credit -> OverdueEvaluator.isOverdue(credit, now));
        Mono<Boolean> cardsOverdue = creditCardRepository.findByCustomerId(customerId)
                .any(card -> OverdueEvaluator.isOverdue(card, now));
        return Mono.zip(creditsOverdue, cardsOverdue)
                .map(tuple -> tuple.getT1() || tuple.getT2())
                .flatMap(overdue -> debtStatusStore.save(customerId, overdue).thenReturn(overdue))
                .doOnNext(overdue -> send(customerId, overdue))
                .then();
    }

    private void send(String customerId, boolean overdue) {
        try {
            DebtStatusChangedEvent event = DebtStatusChangedEvent.builder()
                    .customerId(customerId)
                    .hasOverdueDebt(overdue)
                    .occurredAt(Instant.now())
                    .build();
            kafkaTemplate.send(TOPIC, customerId, objectMapper.writeValueAsString(event));
            log.info("Published debt status customerId={} overdue={}", customerId, overdue);
        } catch (JsonProcessingException ex) {
            log.error("Unable to serialize debt event", ex);
        }
    }
}
