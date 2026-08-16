package com.bank.credit.service;

import com.bank.credit.dto.CreditMovementRequest;
import com.bank.credit.dto.CreditMovementResponse;
import com.bank.credit.exception.BusinessException;
import com.bank.credit.mapper.CreditMapper;
import com.bank.credit.model.CreditMovement;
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

import java.time.Instant;

/**
 * CRUD service for loan credit movement documents.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreditMovementService {

    private final CreditMovementRepository movementRepository;
    private final CreditRepository creditRepository;

    public Single<CreditMovementResponse> create(CreditMovementRequest request) {
        return RxJava3Adapter.monoToSingle(
                creditRepository.findById(request.getCreditId())
                        .switchIfEmpty(Mono.error(new BusinessException("Credit not found", HttpStatus.NOT_FOUND)))
                        .flatMap(credit -> {
                            CreditMovement movement = CreditMapper.toCreditMovementEntity(request);
                            movement.setBalanceAfter(credit.getOutstandingBalance());
                            return movementRepository.save(movement);
                        })
                        .map(CreditMapper::toCreditMovementResponse)
        );
    }

    public Observable<CreditMovementResponse> findAll() {
        return RxJava3Adapter.fluxToObservable(
                movementRepository.findAll().map(CreditMapper::toCreditMovementResponse)
        );
    }

    public Observable<CreditMovementResponse> findByCreditId(String creditId) {
        return RxJava3Adapter.fluxToObservable(
                movementRepository.findByCreditIdOrderByOccurredAtDesc(creditId)
                        .map(CreditMapper::toCreditMovementResponse)
        );
    }

    public Single<CreditMovementResponse> findById(String id) {
        return RxJava3Adapter.monoToSingle(
                movementRepository.findById(id)
                        .switchIfEmpty(Mono.error(new BusinessException("Movement not found", HttpStatus.NOT_FOUND)))
                        .map(CreditMapper::toCreditMovementResponse)
        );
    }

    public Single<CreditMovementResponse> update(String id, CreditMovementRequest request) {
        return RxJava3Adapter.monoToSingle(
                movementRepository.findById(id)
                        .switchIfEmpty(Mono.error(new BusinessException("Movement not found", HttpStatus.NOT_FOUND)))
                        .flatMap(existing -> {
                            existing.setCreditId(request.getCreditId());
                            existing.setCustomerId(request.getCustomerId());
                            existing.setMovementType(request.getMovementType());
                            existing.setAmount(request.getAmount());
                            existing.setOccurredAt(Instant.now());
                            return movementRepository.save(existing);
                        })
                        .map(CreditMapper::toCreditMovementResponse)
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
