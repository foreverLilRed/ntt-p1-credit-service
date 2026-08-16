package com.bank.credit.service;

import com.bank.credit.client.CustomerClient;
import com.bank.credit.dto.ActiveCardResponse;
import com.bank.credit.dto.BalanceResponse;
import com.bank.credit.dto.CreditCardMovementResponse;
import com.bank.credit.dto.CreditCardRequest;
import com.bank.credit.dto.CreditCardResponse;
import com.bank.credit.dto.TransactionRequest;
import com.bank.credit.exception.BusinessException;
import com.bank.credit.mapper.CreditMapper;
import com.bank.credit.model.CreditCard;
import com.bank.credit.model.CreditCardMovement;
import com.bank.credit.model.CreditCardMovementType;
import com.bank.credit.model.CreditCardStatus;
import com.bank.credit.repository.CreditCardMovementRepository;
import com.bank.credit.repository.CreditCardRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Application service for credit card CRUD, purchases and payments.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreditCardService {

    private final CreditCardRepository creditCardRepository;
    private final CreditCardMovementRepository movementRepository;
    private final CustomerClient customerClient;
    private final CreditEligibilityValidator eligibilityValidator;
    private final OverdueDebtGuard overdueDebtGuard;
    private final DebtStatusPublisher debtStatusPublisher;

    public Single<CreditCardResponse> create(CreditCardRequest request) {
        log.info("Creating credit card type={} for customerId={}", request.getCardType(), request.getCustomerId());
        return RxJava3Adapter.monoToSingle(
                customerClient.findById(request.getCustomerId())
                        .flatMap(customer -> overdueDebtGuard.rejectIfOverdue(customer.getId())
                                .then(eligibilityValidator.validateCreditCardCreation(customer, request))
                                .then(Mono.defer(() ->
                                        creditCardRepository.save(CreditMapper.toCreditCardEntity(request)))))
                        .flatMap(saved -> debtStatusPublisher.publish(saved.getCustomerId()).thenReturn(saved))
                        .map(CreditMapper::toCreditCardResponse)
        );
    }

    public Observable<CreditCardResponse> findAll() {
        return RxJava3Adapter.fluxToObservable(
                creditCardRepository.findAll().map(CreditMapper::toCreditCardResponse)
        );
    }

    public Single<CreditCardResponse> findById(String id) {
        return RxJava3Adapter.monoToSingle(findCreditCard(id).map(CreditMapper::toCreditCardResponse));
    }

    public Single<CreditCardResponse> update(String id, CreditCardRequest request) {
        return RxJava3Adapter.monoToSingle(
                findCreditCard(id)
                        .flatMap(card -> customerClient.findById(card.getCustomerId())
                                .flatMap(customer -> eligibilityValidator.validateCreditCardCreation(customer, request)
                                        .then(Mono.defer(() -> creditCardRepository.save(
                                                CreditMapper.applyCreditCardUpdate(card, request))))))
                        .flatMap(saved -> debtStatusPublisher.publish(saved.getCustomerId()).thenReturn(saved))
                        .map(CreditMapper::toCreditCardResponse)
        );
    }

    public Completable delete(String id) {
        return RxJava3Adapter.monoToCompletable(
                findCreditCard(id).flatMap(card -> creditCardRepository.deleteById(id)).then()
        );
    }

    public Single<BalanceResponse> getBalance(String id) {
        return RxJava3Adapter.monoToSingle(findCreditCard(id).map(CreditMapper::toCreditCardBalance));
    }

    public Single<CreditCardResponse> purchase(String id, TransactionRequest request) {
        return RxJava3Adapter.monoToSingle(
                applyCardMovement(id, request.getAmount(), CreditCardMovementType.PURCHASE, request.getPayerCustomerId())
                        .map(CreditMapper::toCreditCardResponse)
        );
    }

    public Single<CreditCardResponse> pay(String id, TransactionRequest request) {
        return RxJava3Adapter.monoToSingle(
                applyCardMovement(id, request.getAmount(), CreditCardMovementType.PAYMENT, request.getPayerCustomerId())
                        .map(CreditMapper::toCreditCardResponse)
        );
    }

    private Mono<CreditCard> findCreditCard(String id) {
        return creditCardRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("Credit card not found", HttpStatus.NOT_FOUND)));
    }

    private Mono<CreditCard> applyCardMovement(String cardId, BigDecimal amount, CreditCardMovementType movementType,
                                               String payerCustomerId) {
        return findCreditCard(cardId)
                .flatMap(card -> {
                    if (card.getStatus() != CreditCardStatus.ACTIVE) {
                        return Mono.error(new BusinessException("Credit card is not active", HttpStatus.BAD_REQUEST));
                    }
                    BigDecimal newBalance = movementType == CreditCardMovementType.PURCHASE
                            ? card.getCurrentBalance().add(amount)
                            : card.getCurrentBalance().subtract(amount);
                    if (movementType == CreditCardMovementType.PURCHASE
                            && newBalance.compareTo(card.getCreditLimit()) > 0) {
                        return Mono.error(new BusinessException("Purchase exceeds credit limit",
                                HttpStatus.BAD_REQUEST));
                    }
                    if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                        return Mono.error(new BusinessException("Payment exceeds current balance",
                                HttpStatus.BAD_REQUEST));
                    }
                    card.setCurrentBalance(newBalance);
                    card.setUpdatedAt(Instant.now());
                    CreditCardMovement movement = CreditCardMovement.builder()
                            .creditCardId(card.getId())
                            .customerId(card.getCustomerId())
                            .payerCustomerId(payerCustomerId)
                            .movementType(movementType)
                            .amount(amount)
                            .balanceAfter(newBalance)
                            .occurredAt(Instant.now())
                            .build();
                    return movementRepository.save(movement)
                            .then(creditCardRepository.save(card))
                            .flatMap(saved -> debtStatusPublisher.publish(saved.getCustomerId()).thenReturn(saved));
                });
    }

    /**
     * Lists credit cards of a customer.
     *
     * @param customerId customer identifier
     * @return card stream
     */
    public Observable<CreditCardResponse> findByCustomerId(String customerId) {
        return RxJava3Adapter.fluxToObservable(
                creditCardRepository.findByCustomerId(customerId).map(CreditMapper::toCreditCardResponse)
        );
    }

    /**
     * Indicates whether the customer has at least one ACTIVE credit card.
     *
     * @param customerId customer identifier
     * @return active-card flag
     */
    public Single<ActiveCardResponse> hasActiveCard(String customerId) {
        return RxJava3Adapter.monoToSingle(
                creditCardRepository.findByCustomerIdAndStatus(customerId, CreditCardStatus.ACTIVE)
                        .hasElements()
                        .map(has -> ActiveCardResponse.builder().hasActiveCreditCard(has).build())
        );
    }

    /**
     * Returns the most recent credit-card movements of a customer.
     *
     * @param customerId customer identifier
     * @param limit      max items
     * @return movement stream
     */
    public Observable<CreditCardMovementResponse> lastMovements(String customerId, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return RxJava3Adapter.fluxToObservable(
                movementRepository.findByCustomerIdOrderByOccurredAtDesc(customerId)
                        .take(safeLimit)
                        .map(CreditMapper::toCreditCardMovementResponse)
        );
    }
}
