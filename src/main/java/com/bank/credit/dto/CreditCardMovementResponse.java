package com.bank.credit.dto;

import com.bank.credit.model.CreditCardMovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Credit card movement returned by the API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardMovementResponse {

    private String id;
    private String creditCardId;
    private String customerId;
    private CreditCardMovementType movementType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private Instant occurredAt;
}
