package com.bank.credit.controller;

import com.bank.credit.dto.CreditMovementRequest;
import com.bank.credit.dto.CreditMovementResponse;
import com.bank.credit.service.CreditMovementService;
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
 * REST controller for loan credit movement CRUD operations.
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "Credit Movements", description = "Loan credit movement CRUD API")
public class CreditMovementController {

    private final CreditMovementService creditMovementService;

    @PostMapping("/api/v1/credit-movements")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create credit movement")
    public Single<CreditMovementResponse> create(@Valid @RequestBody CreditMovementRequest request) {
        return creditMovementService.create(request);
    }

    @GetMapping("/api/v1/credit-movements")
    @Operation(summary = "List all credit movements")
    public Observable<CreditMovementResponse> findAll() {
        return creditMovementService.findAll();
    }

    @GetMapping("/api/v1/credit-movements/{id}")
    @Operation(summary = "Get credit movement by id")
    public Single<CreditMovementResponse> findById(@PathVariable String id) {
        return creditMovementService.findById(id);
    }

    @PutMapping("/api/v1/credit-movements/{id}")
    @Operation(summary = "Update credit movement")
    public Single<CreditMovementResponse> update(@PathVariable String id,
                                                 @Valid @RequestBody CreditMovementRequest request) {
        return creditMovementService.update(id, request);
    }

    @DeleteMapping("/api/v1/credit-movements/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete credit movement")
    public Completable delete(@PathVariable String id) {
        return creditMovementService.delete(id);
    }

    @GetMapping("/api/v1/credits/{creditId}/movements")
    @Operation(summary = "List movements of a credit")
    public Observable<CreditMovementResponse> findByCreditId(@PathVariable String creditId) {
        return creditMovementService.findByCreditId(creditId);
    }
}
