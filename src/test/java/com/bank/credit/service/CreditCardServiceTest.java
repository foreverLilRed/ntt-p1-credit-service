package com.bank.credit.service;

import com.bank.credit.client.CustomerClient;
import com.bank.credit.dto.ActiveCardResponse;
import com.bank.credit.dto.CreditCardMovementResponse;
import com.bank.credit.model.CreditCardMovement;
import com.bank.credit.model.CreditCardMovementType;
import com.bank.credit.model.CreditCardStatus;
import com.bank.credit.repository.CreditCardMovementRepository;
import com.bank.credit.repository.CreditCardRepository;
import io.reactivex.rxjava3.observers.TestObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.stream.IntStream;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditCardServiceTest {

    @Mock
    private CreditCardRepository creditCardRepository;
    @Mock
    private CreditCardMovementRepository movementRepository;
    @Mock
    private CustomerClient customerClient;
    @Mock
    private CreditEligibilityValidator eligibilityValidator;

    @InjectMocks
    private CreditCardService creditCardService;

    @Test
    void hasActiveCardTrue() {
        when(creditCardRepository.findByCustomerIdAndStatus("c1", CreditCardStatus.ACTIVE))
                .thenReturn(Flux.just(com.bank.credit.model.CreditCard.builder().id("card1").build()));
        TestObserver<ActiveCardResponse> observer = creditCardService.hasActiveCard("c1").test();
        observer.assertComplete();
        observer.assertValue(ActiveCardResponse::isHasActiveCreditCard);
    }

    @Test
    void hasActiveCardFalse() {
        when(creditCardRepository.findByCustomerIdAndStatus("c1", CreditCardStatus.ACTIVE))
                .thenReturn(Flux.empty());
        TestObserver<ActiveCardResponse> observer = creditCardService.hasActiveCard("c1").test();
        observer.assertComplete();
        observer.assertValue(response -> !response.isHasActiveCreditCard());
    }

    @Test
    void lastMovementsRespectsLimitTen() {
        Flux<CreditCardMovement> movements = Flux.fromStream(IntStream.range(0, 15).mapToObj(i ->
                CreditCardMovement.builder()
                        .id("m" + i)
                        .creditCardId("card1")
                        .customerId("c1")
                        .movementType(CreditCardMovementType.PURCHASE)
                        .amount(BigDecimal.ONE)
                        .balanceAfter(BigDecimal.ONE)
                        .occurredAt(Instant.parse("2026-01-01T00:00:00Z"))
                        .build()));
        when(movementRepository.findByCustomerIdOrderByOccurredAtDesc("c1")).thenReturn(movements);
        TestObserver<CreditCardMovementResponse> observer = creditCardService.lastMovements("c1", 10).test();
        observer.assertComplete();
        observer.assertValueCount(10);
    }
}
