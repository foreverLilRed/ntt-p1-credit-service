package com.bank.credit.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Event published when a customer's overdue-debt flag changes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebtStatusChangedEvent {

    private String customerId;
    private boolean hasOverdueDebt;
    private Instant occurredAt;
}
