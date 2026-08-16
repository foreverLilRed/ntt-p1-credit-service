package com.bank.credit.dto;

import com.bank.credit.model.CreditCardMovementType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Payload to create or update a credit card movement (administrative CRUD).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardMovementRequest {

    @NotBlank
    private String creditCardId;

    @NotBlank
    private String customerId;

    @NotNull
    private CreditCardMovementType movementType;

    @NotNull
    @DecimalMin(value = "0.01", message = "amount must be greater than zero")
    private BigDecimal amount;
}
