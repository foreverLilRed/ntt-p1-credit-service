package com.bank.credit.dto;

import com.bank.credit.model.CreditMovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Loan credit movement returned by the API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditMovementResponse {

    private String id;
    private String creditId;
    private String customerId;
    private CreditMovementType movementType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private Instant occurredAt;
}
