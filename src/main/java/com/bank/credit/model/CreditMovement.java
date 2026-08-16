package com.bank.credit.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Historical movement on a loan credit.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "credit_movements")
public class CreditMovement {

    @Id
    private String id;

    private String creditId;

    private String customerId;

    private CreditMovementType movementType;

    private BigDecimal amount;

    private BigDecimal balanceAfter;

    private Instant occurredAt;

    private String payerCustomerId;
}
