package com.bank.credit.service;

import com.bank.credit.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Blocks product acquisition when the customer has overdue debt.
 */
@Component
@RequiredArgsConstructor
public class OverdueDebtGuard {

    private final DebtStatusStore debtStatusStore;

    /**
     * Rejects the operation if the customer currently has overdue debt.
     *
     * @param customerId customer
     * @return completion or error
     */
    public Mono<Void> rejectIfOverdue(String customerId) {
        return debtStatusStore.hasOverdueDebt(customerId)
                .flatMap(overdue -> {
                    if (Boolean.TRUE.equals(overdue)) {
                        return Mono.error(new BusinessException(
                                "Customer has overdue credit debt and cannot acquire a new product",
                                HttpStatus.BAD_REQUEST));
                    }
                    return Mono.empty();
                });
    }
}
