package com.nepse.tracker.dto;

import lombok.Data;

import java.util.List;
@Data
public class TradePerformanceDto {
    // 1. Performance Matrix Metrics
    private int totalClosedTrades;
    private int winningTrades;
    private int losingTrades;
    private double winRate; // e.g. 70.5

    private double avgWin;
    private double avgLoss;

    private String bestTradeSymbol;
    private double bestTradeAmount;
    private String worstTradeSymbol;
    private double worstTradeAmount;

    private double profitFactor;
    private double expectancy;
    private double totalReturn; // Net profit/loss of all closed trades

    // 2. K-Means Diagnostics
    private List<ClusterWarning> behavioralWarnings;

    public TradePerformanceDto() {
    }

    // Inner Class for Cluster Diagnostics
    public static class ClusterWarning {
        private String behaviorName;
        private String diagnosis;
        private int tradeCount;

        public ClusterWarning(String behaviorName, String diagnosis, int tradeCount) {
            this.behaviorName = behaviorName;
            this.diagnosis = diagnosis;
            this.tradeCount = tradeCount;
        }

        public String getBehaviorName() {
            return behaviorName;
        }

        public String getDiagnosis() {
            return diagnosis;
        }

        public int getTradeCount() {
            return tradeCount;
        }
    }


}