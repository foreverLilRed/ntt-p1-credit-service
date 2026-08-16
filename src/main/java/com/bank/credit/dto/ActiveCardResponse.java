package com.bank.credit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Projection used by account-service to verify credit-card ownership.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveCardResponse {

    private boolean hasActiveCreditCard;
}
