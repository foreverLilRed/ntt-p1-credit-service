package com.bank.credit.dto;

import com.bank.credit.model.CreditMovementType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Payload to create or update a loan credit movement (administrative CRUD).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditMovementRequest {

    @NotBlank
    private String creditId;

    @NotBlank
    private String customerId;

    @NotNull
    private CreditMovementType movementType;

    @NotNull
    @DecimalMin(value = "0.01", message = "amount must be greater than zero")
    private BigDecimal amount;
}
