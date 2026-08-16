package com.bank.credit.controller;

import com.bank.credit.dto.ActiveCardResponse;
import com.bank.credit.dto.BalanceResponse;
import com.bank.credit.dto.CreditCardMovementResponse;
import com.bank.credit.dto.CreditCardRequest;
import com.bank.credit.dto.CreditCardResponse;
import com.bank.credit.dto.TransactionRequest;
import com.bank.credit.service.CreditCardService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for credit card CRUD, purchases and payments.
 */
@RestController
@RequestMapping("/api/v1/credit-cards")
@RequiredArgsConstructor
@Tag(name = "Credit Cards", description = "Credit card management API")
public class CreditCardController {

    private final CreditCardService creditCardService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create credit card")
    public Single<CreditCardResponse> create(@Valid @RequestBody CreditCardRequest request) {
        return creditCardService.create(request);
    }

    @GetMapping
    @Operation(summary = "List credit cards")
    public Observable<CreditCardResponse> findAll() {
        return creditCardService.findAll();
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "List credit cards of a customer")
    public Observable<CreditCardResponse> findByCustomer(@PathVariable String customerId) {
        return creditCardService.findByCustomerId(customerId);
    }

    @GetMapping("/customer/{customerId}/active")
    @Operation(summary = "Check if customer has an active credit card")
    public Single<ActiveCardResponse> hasActive(@PathVariable String customerId) {
        return creditCardService.hasActiveCard(customerId);
    }

    @GetMapping("/customer/{customerId}/last-movements")
    @Operation(summary = "Last credit card movements of a customer")
    public Observable<CreditCardMovementResponse> lastMovements(@PathVariable String customerId,
                                                                @RequestParam(defaultValue = "10") int limit) {
        return creditCardService.lastMovements(customerId, limit);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get credit card by id")
    public Single<CreditCardResponse> findById(@PathVariable String id) {
        return creditCardService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update credit card")
    public Single<CreditCardResponse> update(@PathVariable String id,
                                               @Valid @RequestBody CreditCardRequest request) {
        return creditCardService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete credit card")
    public Completable delete(@PathVariable String id) {
        return creditCardService.delete(id);
    }

    @GetMapping("/{id}/balance")
    @Operation(summary = "Get credit card balance and available credit")
    public Single<BalanceResponse> getBalance(@PathVariable String id) {
        return creditCardService.getBalance(id);
    }

    @PostMapping("/{id}/purchases")
    @Operation(summary = "Charge purchase to credit card")
    public Single<CreditCardResponse> purchase(@PathVariable String id,
                                               @Valid @RequestBody TransactionRequest request) {
        return creditCardService.purchase(id, request);
    }

    @PostMapping("/{id}/payments")
    @Operation(summary = "Pay credit card (owner or third party via payerCustomerId)")
    public Single<CreditCardResponse> pay(@PathVariable String id,
                                          @Valid @RequestBody TransactionRequest request) {
        return creditCardService.pay(id, request);
    }
}
