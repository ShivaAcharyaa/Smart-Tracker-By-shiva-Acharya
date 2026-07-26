package com.nepse.tracker.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PortfolioStockDto {
    private String symbol;
    private int units;
    private BigDecimal wacc = BigDecimal.ZERO;
    private String sector;
    // Live Market Data
    private BigDecimal ltp = BigDecimal.ZERO;
    private BigDecimal ltpChange = BigDecimal.ZERO;
    private BigDecimal ltpPercentChange = BigDecimal.ZERO;

    // Calculated Portfolio Metrics
    private BigDecimal investment = BigDecimal.ZERO;
    private BigDecimal receivableAmount = BigDecimal.ZERO;
    private BigDecimal unrealizedLossGain = BigDecimal.ZERO;
    private BigDecimal lossGainPercent = BigDecimal.ZERO;
    private BigDecimal unitLossGain = BigDecimal.ZERO;
    private BigDecimal todaysProfit = BigDecimal.ZERO;

    // Internal use for calculating portfolio-wide Today %
    private BigDecimal previousCloseTotalValue = BigDecimal.ZERO;
    // Add these to PortfolioStockDto.java
    private boolean riskFlagged;
    private int suggestedAveragingUnits;
    private BigDecimal suggestedAveragingPrice;
    private BigDecimal expectedNewWacc;


}