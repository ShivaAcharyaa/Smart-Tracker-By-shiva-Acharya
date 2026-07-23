package com.nepse.tracker.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class TaxOptimizationAlertDto {
    private String symbol;
    private int eligibleQuantity;
    private int daysHeld;
    private int daysRemaining;
    private BigDecimal projectedSavings;
    private String alertMessage;
}