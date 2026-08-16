package com.bank.credit.dto;

import com.bank.credit.model.CreditCardStatus;
import com.bank.credit.model.CreditCardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Credit card representation returned by the API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardResponse {

    private String id;
    private String customerId;
    private CreditCardType cardType;
    private BigDecimal creditLimit;
    private BigDecimal currentBalance;
    private BigDecimal availableCredit;
    private CreditCardStatus status;
    private Instant dueDate;
    private boolean overdue;
    private Instant createdAt;
    private Instant updatedAt;
}
