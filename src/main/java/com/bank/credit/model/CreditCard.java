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
 * Credit card (active product) with a spending limit.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "credit_cards")
public class CreditCard {

    @Id
    private String id;

    private String customerId;

    private CreditCardType cardType;

    private BigDecimal creditLimit;

    /** Amount currently owed on the card. */
    private BigDecimal currentBalance;

    private CreditCardStatus status;

    private Instant dueDate;

    private Instant createdAt;

    private Instant updatedAt;
}
