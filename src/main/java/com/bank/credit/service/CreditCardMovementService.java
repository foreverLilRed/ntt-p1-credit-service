package com.bank.credit.service;

import com.bank.credit.dto.CreditCardMovementRequest;
import com.bank.credit.dto.CreditCardMovementResponse;
import com.bank.credit.exception.BusinessException;
import com.bank.credit.mapper.CreditMapper;
import com.bank.credit.model.CreditCardMovement;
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

import java.time.Instant;

/**
 * CRUD service for credit card movement documents.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreditCardMovementService {

    private final CreditCardMovementRepository movementRepository;
    private final CreditCardRepository creditCardRepository;

    public Single<CreditCardMovementResponse> create(CreditCardMovementRequest request) {
        return RxJava3Adapter.monoToSingle(
                creditCardRepository.findById(request.getCreditCardId())
                        .switchIfEmpty(Mono.error(new BusinessException("Credit card not found", HttpStatus.NOT_FOUND)))
                        .flatMap(card -> {
                            CreditCardMovement movement = CreditMapper.toCreditCardMovementEntity(request);
                            movement.setBalanceAfter(card.getCurrentBalance());
                            return movementRepository.save(movement);
                        })
                        .map(CreditMapper::toCreditCardMovementResponse)
        );
    }

    public Observable<CreditCardMovementResponse> findAll() {
        return RxJava3Adapter.fluxToObservable(
                movementRepository.findAll().map(CreditMapper::toCreditCardMovementResponse)
        );
    }

    public Observable<CreditCardMovementResponse> findByCreditCardId(String creditCardId) {
        return RxJava3Adapter.fluxToObservable(
                movementRepository.findByCreditCardIdOrderByOccurredAtDesc(creditCardId)
                        .map(CreditMapper::toCreditCardMovementResponse)
        );
    }

    public Single<CreditCardMovementResponse> findById(String id) {
        return RxJava3Adapter.monoToSingle(
                movementRepository.findById(id)
                        .switchIfEmpty(Mono.error(new BusinessException("Movement not found", HttpStatus.NOT_FOUND)))
                        .map(CreditMapper::toCreditCardMovementResponse)
        );
    }

    public Single<CreditCardMovementResponse> update(String id, CreditCardMovementRequest request) {
        return RxJava3Adapter.monoToSingle(
                movementRepository.findById(id)
                        .switchIfEmpty(Mono.error(new BusinessException("Movement not found", HttpStatus.NOT_FOUND)))
                        .flatMap(existing -> {
                            existing.setCreditCardId(request.getCreditCardId());
                            existing.setCustomerId(request.getCustomerId());
                            existing.setMovementType(request.getMovementType());
                            existing.setAmount(request.getAmount());
                            existing.setOccurredAt(Instant.now());
                            return movementRepository.save(existing);
                        })
                        .map(CreditMapper::toCreditCardMovementResponse)
        );
    }

    public Completable delete(String id) {
        return RxJava3Adapter.monoToCompletable(
                movementRepository.findById(id)
                        .switchIfEmpty(Mono.error(new BusinessException("Movement not found", HttpStatus.NOT_FOUND)))
                        .flatMap(movement -> movementRepository.deleteById(id))
                        .then()
        );
    }
}
