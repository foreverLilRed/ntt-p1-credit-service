package com.bank.credit.controller;

import com.bank.credit.dto.CreditCardMovementRequest;
import com.bank.credit.dto.CreditCardMovementResponse;
import com.bank.credit.service.CreditCardMovementService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for credit card movement CRUD operations.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Credit Card Movements", description = "Credit card movement CRUD API")
public class CreditCardMovementController {

    private final CreditCardMovementService creditCardMovementService;

    @PostMapping("/api/v1/credit-card-movements")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create credit card movement")
    public Single<CreditCardMovementResponse> create(@Valid @RequestBody CreditCardMovementRequest request) {
        return creditCardMovementService.create(request);
    }

    @GetMapping("/api/v1/credit-card-movements")
    @Operation(summary = "List all credit card movements")
    public Observable<CreditCardMovementResponse> findAll() {
        return creditCardMovementService.findAll();
    }

    @GetMapping("/api/v1/credit-card-movements/{id}")
    @Operation(summary = "Get credit card movement by id")
    public Single<CreditCardMovementResponse> findById(@PathVariable String id) {
        return creditCardMovementService.findById(id);
    }

    @PutMapping("/api/v1/credit-card-movements/{id}")
    @Operation(summary = "Update credit card movement")
    public Single<CreditCardMovementResponse> update(@PathVariable String id,
                                                     @Valid @RequestBody CreditCardMovementRequest request) {
        return creditCardMovementService.update(id, request);
    }

    @DeleteMapping("/api/v1/credit-card-movements/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete credit card movement")
    public Completable delete(@PathVariable String id) {
        return creditCardMovementService.delete(id);
    }

    @GetMapping("/api/v1/credit-cards/{creditCardId}/movements")
    @Operation(summary = "List movements of a credit card")
    public Observable<CreditCardMovementResponse> findByCreditCardId(@PathVariable String creditCardId) {
        return creditCardMovementService.findByCreditCardId(creditCardId);
    }
}
