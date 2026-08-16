package com.bank.credit.dto;

import com.bank.credit.model.CreditCardStatus;
import com.bank.credit.model.CreditCardType;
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
 * Payload to create or update a credit card.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardRequest {

    @NotBlank
    private String customerId;

    @NotNull
    private CreditCardType cardType;

    @NotNull
    @DecimalMin(value = "0.01", message = "creditLimit must be greater than zero")
    private BigDecimal creditLimit;

    private CreditCardStatus status;

    private Instant dueDate;
}
