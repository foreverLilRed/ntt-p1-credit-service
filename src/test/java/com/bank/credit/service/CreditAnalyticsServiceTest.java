package com.bank.credit.service;

import com.bank.credit.dto.CreditProductMetricDto;
import com.bank.credit.model.Credit;
import com.bank.credit.model.CreditCard;
import com.bank.credit.model.CreditCardMovement;
import com.bank.credit.model.CreditCardType;
import com.bank.credit.model.CreditMovement;
import com.bank.credit.model.CreditType;
import com.bank.credit.repository.CreditCardMovementRepository;
import com.bank.credit.repository.CreditCardRepository;
import com.bank.credit.repository.CreditMovementRepository;
import com.bank.credit.repository.CreditRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import io.reactivex.rxjava3.observers.TestObserver;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditAnalyticsServiceTest {

    @Mock
    private CreditRepository creditRepository;
    @Mock
    private CreditCardRepository creditCardRepository;
    @Mock
    private CreditMovementRepository creditMovementRepository;
    @Mock
    private CreditCardMovementRepository creditCardMovementRepository;

    @InjectMocks
    private CreditAnalyticsService creditAnalyticsService;

    @Test
    void groupsCreditsAndCards() {
        when(creditRepository.findAll()).thenReturn(Flux.just(
                Credit.builder().id("1").creditType(CreditType.PERSONAL).build()));
        when(creditCardRepository.findAll()).thenReturn(Flux.just(
                CreditCard.builder().id("c1").cardType(CreditCardType.PERSONAL).build()));
        when(creditMovementRepository.findByOccurredAtGreaterThanEqualAndOccurredAtLessThan(any(), any()))
                .thenReturn(Flux.empty());
        when(creditCardMovementRepository.findByOccurredAtGreaterThanEqualAndOccurredAtLessThan(any(), any()))
                .thenReturn(Flux.empty());

        TestObserver<CreditProductMetricDto> observer = creditAnalyticsService
                .productReport(Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-02-01T00:00:00Z"))
                .test();
        observer.assertComplete();
        observer.assertValueCount(2);
        List<CreditProductMetricDto> values = observer.values();
        observer.assertValueCount(values.size());
    }

    @Test
    void sumsMovementAmountsByProduct() {
        when(creditRepository.findAll()).thenReturn(Flux.just(
                Credit.builder().id("1").creditType(CreditType.PERSONAL).build()));
        when(creditCardRepository.findAll()).thenReturn(Flux.just(
                CreditCard.builder().id("c1").cardType(CreditCardType.PERSONAL).build()));
        when(creditMovementRepository.findByOccurredAtGreaterThanEqualAndOccurredAtLessThan(any(), any()))
                .thenReturn(Flux.just(CreditMovement.builder()
                        .creditId("1").amount(new BigDecimal("40")).build()));
        when(creditCardMovementRepository.findByOccurredAtGreaterThanEqualAndOccurredAtLessThan(any(), any()))
                .thenReturn(Flux.just(CreditCardMovement.builder()
                        .creditCardId("c1").amount(new BigDecimal("15")).build()));

        TestObserver<CreditProductMetricDto> observer = creditAnalyticsService
                .productReport(Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-02-01T00:00:00Z"))
                .test();
        observer.assertComplete();
        observer.assertValueCount(2);
        java.util.List<CreditProductMetricDto> items = observer.values();
        org.junit.jupiter.api.Assertions.assertTrue(items.stream().anyMatch(item ->
                "PERSONAL".equals(item.getProduct())
                        && item.getMovementAmount().compareTo(new BigDecimal("40")) == 0));
        org.junit.jupiter.api.Assertions.assertTrue(items.stream().anyMatch(item ->
                "CARD-PERSONAL".equals(item.getProduct())
                        && item.getMovementAmount().compareTo(new BigDecimal("15")) == 0));
    }
}
