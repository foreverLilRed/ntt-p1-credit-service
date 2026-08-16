package com.bank.credit.mapper;

import com.bank.credit.service.OverdueEvaluator;
import com.bank.credit.dto.BalanceResponse;
import com.bank.credit.dto.CreditCardMovementRequest;
import com.bank.credit.dto.CreditCardMovementResponse;
import com.bank.credit.dto.CreditCardRequest;
import com.bank.credit.dto.CreditCardResponse;
import com.bank.credit.dto.CreditMovementRequest;
import com.bank.credit.dto.CreditMovementResponse;
import com.bank.credit.dto.CreditRequest;
import com.bank.credit.dto.CreditResponse;
import com.bank.credit.model.Credit;
import com.bank.credit.model.CreditCard;
import com.bank.credit.model.CreditCardMovement;
import com.bank.credit.model.CreditCardStatus;
import com.bank.credit.model.CreditMovement;
import com.bank.credit.model.CreditStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Maps between credit domain entities and API DTOs.
 */
public final class CreditMapper {

    private CreditMapper() {
    }

    public static Credit toCreditEntity(CreditRequest request) {
        Instant now = Instant.now();
        Instant due = request.getDueDate() != null ? request.getDueDate() : OverdueEvaluator.defaultDueDate(now);
        return Credit.builder()
                .customerId(request.getCustomerId())
                .creditType(request.getCreditType())
                .principalAmount(request.getPrincipalAmount())
                .outstandingBalance(request.getPrincipalAmount())
                .status(request.getStatus() != null ? request.getStatus() : CreditStatus.ACTIVE)
                .dueDate(due)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public static Credit applyCreditUpdate(Credit credit, CreditRequest request) {
        credit.setCreditType(request.getCreditType());
        credit.setPrincipalAmount(request.getPrincipalAmount());
        if (request.getStatus() != null) {
            credit.setStatus(request.getStatus());
        }
        if (request.getDueDate() != null) {
            credit.setDueDate(request.getDueDate());
        }
        credit.setUpdatedAt(Instant.now());
        return credit;
    }

    public static CreditResponse toCreditResponse(Credit credit) {
        return CreditResponse.builder()
                .id(credit.getId())
                .customerId(credit.getCustomerId())
                .creditType(credit.getCreditType())
                .principalAmount(credit.getPrincipalAmount())
                .outstandingBalance(credit.getOutstandingBalance())
                .status(credit.getStatus())
                .dueDate(credit.getDueDate())
                .overdue(OverdueEvaluator.isOverdue(credit, Instant.now()))
                .createdAt(credit.getCreatedAt())
                .updatedAt(credit.getUpdatedAt())
                .build();
    }

    public static BalanceResponse toCreditBalance(Credit credit) {
        return BalanceResponse.builder()
                .productId(credit.getId())
                .customerId(credit.getCustomerId())
                .outstandingBalance(credit.getOutstandingBalance())
                .availableCredit(null)
                .build();
    }

    public static CreditCard toCreditCardEntity(CreditCardRequest request) {
        Instant now = Instant.now();
        Instant due = request.getDueDate() != null ? request.getDueDate() : OverdueEvaluator.defaultDueDate(now);
        return CreditCard.builder()
                .customerId(request.getCustomerId())
                .cardType(request.getCardType())
                .creditLimit(request.getCreditLimit())
                .currentBalance(BigDecimal.ZERO)
                .status(request.getStatus() != null ? request.getStatus() : CreditCardStatus.ACTIVE)
                .dueDate(due)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public static CreditCard applyCreditCardUpdate(CreditCard card, CreditCardRequest request) {
        card.setCardType(request.getCardType());
        card.setCreditLimit(request.getCreditLimit());
        if (request.getStatus() != null) {
            card.setStatus(request.getStatus());
        }
        if (request.getDueDate() != null) {
            card.setDueDate(request.getDueDate());
        }
        card.setUpdatedAt(Instant.now());
        return card;
    }

    public static CreditCardResponse toCreditCardResponse(CreditCard card) {
        BigDecimal available = card.getCreditLimit().subtract(card.getCurrentBalance());
        return CreditCardResponse.builder()
                .id(card.getId())
                .customerId(card.getCustomerId())
                .cardType(card.getCardType())
                .creditLimit(card.getCreditLimit())
                .currentBalance(card.getCurrentBalance())
                .availableCredit(available)
                .status(card.getStatus())
                .dueDate(card.getDueDate())
                .overdue(OverdueEvaluator.isOverdue(card, Instant.now()))
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }

    public static BalanceResponse toCreditCardBalance(CreditCard card) {
        return BalanceResponse.builder()
                .productId(card.getId())
                .customerId(card.getCustomerId())
                .outstandingBalance(card.getCurrentBalance())
                .availableCredit(card.getCreditLimit().subtract(card.getCurrentBalance()))
                .build();
    }

    public static CreditMovement toCreditMovementEntity(CreditMovementRequest request) {
        return CreditMovement.builder()
                .creditId(request.getCreditId())
                .customerId(request.getCustomerId())
                .movementType(request.getMovementType())
                .amount(request.getAmount())
                .occurredAt(Instant.now())
                .build();
    }

    public static CreditMovementResponse toCreditMovementResponse(CreditMovement movement) {
        return CreditMovementResponse.builder()
                .id(movement.getId())
                .creditId(movement.getCreditId())
                .customerId(movement.getCustomerId())
                .movementType(movement.getMovementType())
                .amount(movement.getAmount())
                .balanceAfter(movement.getBalanceAfter())
                .occurredAt(movement.getOccurredAt())
                .build();
    }

    public static CreditCardMovement toCreditCardMovementEntity(CreditCardMovementRequest request) {
        return CreditCardMovement.builder()
                .creditCardId(request.getCreditCardId())
                .customerId(request.getCustomerId())
                .movementType(request.getMovementType())
                .amount(request.getAmount())
                .occurredAt(Instant.now())
                .build();
    }

    public static CreditCardMovementResponse toCreditCardMovementResponse(CreditCardMovement movement) {
        return CreditCardMovementResponse.builder()
                .id(movement.getId())
                .creditCardId(movement.getCreditCardId())
                .customerId(movement.getCustomerId())
                .movementType(movement.getMovementType())
                .amount(movement.getAmount())
                .balanceAfter(movement.getBalanceAfter())
                .occurredAt(movement.getOccurredAt())
                .build();
    }
}
