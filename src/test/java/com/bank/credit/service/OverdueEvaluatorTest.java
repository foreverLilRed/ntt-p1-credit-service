package com.bank.credit.service;

import com.bank.credit.model.Credit;
import com.bank.credit.model.CreditCard;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverdueEvaluatorTest {

    @Test
    void creditIsOverdueWhenDueDatePassedWithBalance() {
        Instant now = Instant.parse("2026-08-16T00:00:00Z");
        Credit credit = Credit.builder()
                .outstandingBalance(new BigDecimal("10"))
                .dueDate(Instant.parse("2026-08-01T00:00:00Z"))
                .build();
        assertTrue(OverdueEvaluator.isOverdue(credit, now));
    }

    @Test
    void creditIsNotOverdueWhenSettled() {
        Instant now = Instant.parse("2026-08-16T00:00:00Z");
        Credit credit = Credit.builder()
                .outstandingBalance(BigDecimal.ZERO)
                .dueDate(Instant.parse("2026-08-01T00:00:00Z"))
                .build();
        assertFalse(OverdueEvaluator.isOverdue(credit, now));
    }

    @Test
    void cardIsOverdueWhenDueDatePassedWithBalance() {
        Instant now = Instant.parse("2026-08-16T00:00:00Z");
        CreditCard card = CreditCard.builder()
                .currentBalance(new BigDecimal("5"))
                .dueDate(Instant.parse("2026-07-01T00:00:00Z"))
                .build();
        assertTrue(OverdueEvaluator.isOverdue(card, now));
    }

    @Test
    void defaultDueDateIsThirtyDays() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        assertTrue(OverdueEvaluator.defaultDueDate(now).equals(now.plusSeconds(30L * 24 * 3600)));
    }
}
