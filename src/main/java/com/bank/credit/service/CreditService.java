package com.bank.credit.service;

import com.bank.credit.client.CustomerClient;
import com.bank.credit.dto.BalanceResponse;
import com.bank.credit.dto.CreditRequest;
import com.bank.credit.dto.CreditResponse;
import com.bank.credit.dto.TransactionRequest;
import com.bank.credit.exception.BusinessException;
import com.bank.credit.mapper.CreditMapper;
import com.bank.credit.model.Credit;
import com.bank.credit.model.CreditMovement;
import com.bank.credit.model.CreditMovementType;
import com.bank.credit.model.CreditStatus;
import com.bank.credit.repository.CreditMovementRepository;
import com.bank.credit.repository.CreditRepository;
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
 * Application service for loan credit CRUD and payment operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreditService {

    private final CreditRepository creditRepository;
    private final CreditMovementRepository movementRepository;
    private final CustomerClient customerClient;
    private final CreditEligibilityValidator eligibilityValidator;
    private final OverdueDebtGuard overdueDebtGuard;
    private final DebtStatusPublisher debtStatusPublisher;

    public Single<CreditResponse> create(CreditRequest request) {
        log.info("Creating credit type={} for customerId={}", request.getCreditType(), request.getCustomerId());
        return RxJava3Adapter.monoToSingle(
                customerClient.findById(request.getCustomerId())
                        .flatMap(customer -> overdueDebtGuard.rejectIfOverdue(customer.getId())
                                .then(eligibilityValidator.validateCreditCreation(customer, request))
                                .then(Mono.defer(() -> creditRepository.save(CreditMapper.toCreditEntity(request)))))
                        .flatMap(saved -> debtStatusPublisher.publish(saved.getCustomerId()).thenReturn(saved))
                        .map(CreditMapper::toCreditResponse)
        );
    }

    public Observable<CreditResponse> findAll() {
        return RxJava3Adapter.fluxToObservable(
                creditRepository.findAll().map(CreditMapper::toCreditResponse)
        );
    }

    public Single<CreditResponse> findById(String id) {
        return RxJava3Adapter.monoToSingle(findCredit(id).map(CreditMapper::toCreditResponse));
    }

    public Single<CreditResponse> update(String id, CreditRequest request) {
        return RxJava3Adapter.monoToSingle(
                findCredit(id)
                        .flatMap(credit -> customerClient.findById(credit.getCustomerId())
                                .flatMap(customer -> eligibilityValidator.validateCreditUpdate(customer, request)
                                        .then(Mono.defer(() -> creditRepository.save(
                                                CreditMapper.applyCreditUpdate(credit, request))))))
                        .flatMap(saved -> debtStatusPublisher.publish(saved.getCustomerId()).thenReturn(saved))
                        .map(CreditMapper::toCreditResponse)
        );
    }

    public Completable delete(String id) {
        return RxJava3Adapter.monoToCompletable(findCredit(id).flatMap(c -> creditRepository.deleteById(id)).then());
    }

    public Single<BalanceResponse> getBalance(String id) {
        return RxJava3Adapter.monoToSingle(findCredit(id).map(CreditMapper::toCreditBalance));
    }

    public Single<CreditResponse> pay(String id, TransactionRequest request) {
        return RxJava3Adapter.monoToSingle(
                applyCreditMovement(id, request.getAmount(), CreditMovementType.PAYMENT, request.getPayerCustomerId())
                        .map(CreditMapper::toCreditResponse)
        );
    }

    private Mono<Credit> findCredit(String id) {
        return creditRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("Credit not found", HttpStatus.NOT_FOUND)));
    }

    private Mono<Credit> applyCreditMovement(String creditId, BigDecimal amount, CreditMovementType movementType,
                                             String payerCustomerId) {
        return findCredit(creditId)
                .flatMap(credit -> {
                    if (credit.getStatus() != CreditStatus.ACTIVE) {
                        return Mono.error(new BusinessException("Credit is not active", HttpStatus.BAD_REQUEST));
                    }
                    BigDecimal newBalance = movementType == CreditMovementType.PAYMENT
                            ? credit.getOutstandingBalance().subtract(amount)
                            : credit.getOutstandingBalance().add(amount);
                    if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                        return Mono.error(new BusinessException("Payment exceeds outstanding balance",
                                HttpStatus.BAD_REQUEST));
                    }
                    credit.setOutstandingBalance(newBalance);
                    credit.setUpdatedAt(Instant.now());
                    CreditMovement movement = CreditMovement.builder()
                            .creditId(credit.getId())
                            .customerId(credit.getCustomerId())
                            .payerCustomerId(payerCustomerId)
                            .movementType(movementType)
                            .amount(amount)
                            .balanceAfter(newBalance)
                            .occurredAt(Instant.now())
                            .build();
                    return movementRepository.save(movement)
                            .then(creditRepository.save(credit))
                            .flatMap(saved -> debtStatusPublisher.publish(saved.getCustomerId()).thenReturn(saved));
                });
    }
}
