package com.bank.credit.service;

import com.bank.credit.dto.CreditProductMetricDto;
import com.bank.credit.model.Credit;
import com.bank.credit.model.CreditCard;
import com.bank.credit.model.CreditCardMovement;
import com.bank.credit.model.CreditMovement;
import com.bank.credit.repository.CreditCardMovementRepository;
import com.bank.credit.repository.CreditCardRepository;
import com.bank.credit.repository.CreditMovementRepository;
import com.bank.credit.repository.CreditRepository;
import io.reactivex.rxjava3.core.Observable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Builds credit and credit-card product reports for a date range.
 */
@Service
@RequiredArgsConstructor
public class CreditAnalyticsService {

    private final CreditRepository creditRepository;
    private final CreditCardRepository creditCardRepository;
    private final CreditMovementRepository creditMovementRepository;
    private final CreditCardMovementRepository creditCardMovementRepository;

    /**
     * Aggregates credits and cards using Streams.
     *
     * @param from inclusive start
     * @param to   exclusive end
     * @return metrics
     */
    public Observable<CreditProductMetricDto> productReport(Instant from, Instant to) {
        return RxJava3Adapter.fluxToObservable(
                Mono.zip(
                                creditRepository.findAll().collectList(),
                                creditCardRepository.findAll().collectList(),
                                creditMovementRepository
                                        .findByOccurredAtGreaterThanEqualAndOccurredAtLessThan(from, to)
                                        .collectList(),
                                creditCardMovementRepository
                                        .findByOccurredAtGreaterThanEqualAndOccurredAtLessThan(from, to)
                                        .collectList()
                        )
                        .flatMapMany(tuple -> {
                            List<CreditProductMetricDto> metrics = tuple.getT1().stream()
                                    .collect(Collectors.groupingBy(credit -> credit.getCreditType().name()))
                                    .entrySet()
                                    .stream()
                                    .map(entry -> creditMetric(entry.getKey(), entry.getValue(), tuple.getT3()))
                                    .collect(Collectors.toList());
                            metrics.addAll(tuple.getT2().stream()
                                    .collect(Collectors.groupingBy(card -> "CARD-" + card.getCardType().name()))
                                    .entrySet()
                                    .stream()
                                    .map(entry -> cardMetric(entry.getKey(), entry.getValue(), tuple.getT4()))
                                    .collect(Collectors.toList()));
                            return Flux.fromIterable(metrics);
                        })
        );
    }

    private CreditProductMetricDto creditMetric(String product, List<Credit> credits,
                                                List<CreditMovement> movements) {
        List<String> ids = credits.stream().map(Credit::getId).collect(Collectors.toList());
        List<CreditMovement> related = movements.stream()
                .filter(movement -> ids.contains(movement.getCreditId()))
                .collect(Collectors.toList());
        return CreditProductMetricDto.builder()
                .product(product)
                .count(credits.size())
                .movementCount(related.size())
                .movementAmount(related.stream().map(CreditMovement::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                .build();
    }

    private CreditProductMetricDto cardMetric(String product, List<CreditCard> cards,
                                              List<CreditCardMovement> movements) {
        List<String> ids = cards.stream().map(CreditCard::getId).collect(Collectors.toList());
        List<CreditCardMovement> related = movements.stream()
                .filter(movement -> ids.contains(movement.getCreditCardId()))
                .collect(Collectors.toList());
        return CreditProductMetricDto.builder()
                .product(product)
                .count(cards.size())
                .movementCount(related.size())
                .movementAmount(related.stream().map(CreditCardMovement::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                .build();
    }
}
