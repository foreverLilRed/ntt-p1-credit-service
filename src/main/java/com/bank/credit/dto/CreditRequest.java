package com.bank.credit.dto;

import com.bank.credit.model.CreditStatus;
import com.bank.credit.model.CreditType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Payload to create or update a loan credit.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditRequest {

    @NotBlank
    private String customerId;

    @NotNull
    private CreditType creditType;

    @NotNull
    @DecimalMin(value = "0.01", message = "principalAmount must be greater than zero")
    private BigDecimal principalAmount;

    private CreditStatus status;

    private Instant dueDate;
}
