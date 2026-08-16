package com.bank.credit.dto;

import com.bank.credit.model.CreditStatus;
import com.bank.credit.model.CreditType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Loan credit representation returned by the API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditResponse {

    private String id;
    private String customerId;
    private CreditType creditType;
    private BigDecimal principalAmount;
    private BigDecimal outstandingBalance;
    private CreditStatus status;
    private Instant dueDate;
    private boolean overdue;
    private Instant createdAt;
    private Instant updatedAt;
}
