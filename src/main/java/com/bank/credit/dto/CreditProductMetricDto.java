package com.bank.credit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Aggregated credit product metrics for reporting.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditProductMetricDto {

    private String product;
    private long count;
    private long movementCount;
    private BigDecimal movementAmount;
}
