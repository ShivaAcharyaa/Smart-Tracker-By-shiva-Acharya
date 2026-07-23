package com.nepse.tracker.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PortfolioTotalsDto {
    private BigDecimal totalValue = BigDecimal.ZERO;
    private BigDecimal todaysProfit = BigDecimal.ZERO;
    private BigDecimal todaysPercent = BigDecimal.ZERO;

    // Fields for Overall P/L
    private BigDecimal totalInvestment = BigDecimal.ZERO;
    private BigDecimal overallProfit = BigDecimal.ZERO;
    private BigDecimal overallPercent = BigDecimal.ZERO;
}