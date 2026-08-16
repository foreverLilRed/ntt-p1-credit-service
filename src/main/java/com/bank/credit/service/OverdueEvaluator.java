package com.bank.credit.service;

import com.bank.credit.model.Credit;
import com.bank.credit.model.CreditCard;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Evaluates whether a credit product is overdue.
 */
public final class OverdueEvaluator {

    private OverdueEvaluator() {
    }

    /**
     * Loan is overdue when it still has balance and the due date passed.
     *
     * @param credit loan
     * @param now    clock
     * @return true when overdue
     */
    public static boolean isOverdue(Credit credit, Instant now) {
        if (credit == null || credit.getDueDate() == null || now == null) {
            return false;
        }
        BigDecimal balance = credit.getOutstandingBalance() == null ? BigDecimal.ZERO : credit.getOutstandingBalance();
        return balance.compareTo(BigDecimal.ZERO) > 0 && credit.getDueDate().isBefore(now);
    }

    /**
     * Card is overdue when it still has balance and the due date passed.
     *
     * @param card card
     * @param now  clock
     * @return true when overdue
     */
    public static boolean isOverdue(CreditCard card, Instant now) {
        if (card == null || card.getDueDate() == null || now == null) {
            return false;
        }
        BigDecimal balance = card.getCurrentBalance() == null ? BigDecimal.ZERO : card.getCurrentBalance();
        return balance.compareTo(BigDecimal.ZERO) > 0 && card.getDueDate().isBefore(now);
    }

    /**
     * Default due date: 30 days after creation.
     *
     * @param now clock
     * @return due date
     */
    public static Instant defaultDueDate(Instant now) {
        return now.plusSeconds(30L * 24 * 3600);
    }
}
