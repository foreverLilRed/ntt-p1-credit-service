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
 * Loan credit (active product) owned by a bank customer.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "credits")
public class Credit {

    @Id
    private String id;

    private String customerId;

    private CreditType creditType;

    private BigDecimal principalAmount;

    private BigDecimal outstandingBalance;

    private CreditStatus status;

    private Instant dueDate;

    private Instant createdAt;

    private Instant updatedAt;
}
