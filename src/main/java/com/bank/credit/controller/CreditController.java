package com.bank.credit.controller;

import com.bank.credit.dto.BalanceResponse;
import com.bank.credit.dto.CreditRequest;
import com.bank.credit.dto.CreditResponse;
import com.bank.credit.dto.TransactionRequest;
import com.bank.credit.service.CreditService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for loan credit CRUD and payment operations.
 */
@RestController
@RequestMapping("/api/v1/credits")
@RequiredArgsConstructor
@Tag(name = "Credits", description = "Loan credit management API")
public class CreditController {

    private final CreditService creditService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create credit")
    public Single<CreditResponse> create(@Valid @RequestBody CreditRequest request) {
        return creditService.create(request);
    }

    @GetMapping
    @Operation(summary = "List credits")
    public Observable<CreditResponse> findAll() {
        return creditService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get credit by id")
    public Single<CreditResponse> findById(@PathVariable String id) {
        return creditService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update credit")
    public Single<CreditResponse> update(@PathVariable String id, @Valid @RequestBody CreditRequest request) {
        return creditService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete credit")
    public Completable delete(@PathVariable String id) {
        return creditService.delete(id);
    }

    @GetMapping("/{id}/balance")
    @Operation(summary = "Get credit outstanding balance")
    public Single<BalanceResponse> getBalance(@PathVariable String id) {
        return creditService.getBalance(id);
    }

    @PostMapping("/{id}/payments")
    @Operation(summary = "Pay credit (owner or third party via payerCustomerId)")
    public Single<CreditResponse> pay(@PathVariable String id, @Valid @RequestBody TransactionRequest request) {
        return creditService.pay(id, request);
    }
}
