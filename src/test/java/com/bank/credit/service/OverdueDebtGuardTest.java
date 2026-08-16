package com.bank.credit.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OverdueDebtGuardTest {

    @Mock
    private DebtStatusStore store;

    @Test
    void rejectsWhenOverdue() {
        when(store.hasOverdueDebt("c1")).thenReturn(Mono.just(true));
        OverdueDebtGuard guard = new OverdueDebtGuard(store);
        StepVerifier.create(guard.rejectIfOverdue("c1")).expectError().verify();
    }

    @Test
    void allowsWhenNotOverdue() {
        when(store.hasOverdueDebt("c1")).thenReturn(Mono.just(false));
        OverdueDebtGuard guard = new OverdueDebtGuard(store);
        StepVerifier.create(guard.rejectIfOverdue("c1")).verifyComplete();
    }
}
