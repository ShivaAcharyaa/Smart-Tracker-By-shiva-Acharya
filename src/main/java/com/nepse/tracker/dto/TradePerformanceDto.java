package com.nepse.tracker.dto;

import java.util.List;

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

    // Getters and Setters
    public int getTotalClosedTrades() {
        return totalClosedTrades;
    }

    public void setTotalClosedTrades(int totalClosedTrades) {
        this.totalClosedTrades = totalClosedTrades;
    }

    public int getWinningTrades() {
        return winningTrades;
    }

    public void setWinningTrades(int winningTrades) {
        this.winningTrades = winningTrades;
    }

    public int getLosingTrades() {
        return losingTrades;
    }

    public void setLosingTrades(int losingTrades) {
        this.losingTrades = losingTrades;
    }

    public double getWinRate() {
        return winRate;
    }

    public void setWinRate(double winRate) {
        this.winRate = winRate;
    }

    public double getAvgWin() {
        return avgWin;
    }

    public void setAvgWin(double avgWin) {
        this.avgWin = avgWin;
    }

    public double getAvgLoss() {
        return avgLoss;
    }

    public void setAvgLoss(double avgLoss) {
        this.avgLoss = avgLoss;
    }

    public String getBestTradeSymbol() {
        return bestTradeSymbol;
    }

    public void setBestTradeSymbol(String bestTradeSymbol) {
        this.bestTradeSymbol = bestTradeSymbol;
    }

    public double getBestTradeAmount() {
        return bestTradeAmount;
    }

    public void setBestTradeAmount(double bestTradeAmount) {
        this.bestTradeAmount = bestTradeAmount;
    }

    public String getWorstTradeSymbol() {
        return worstTradeSymbol;
    }

    public void setWorstTradeSymbol(String worstTradeSymbol) {
        this.worstTradeSymbol = worstTradeSymbol;
    }

    public double getProfitFactor() {
        return profitFactor;
    }

    public void setProfitFactor(double profitFactor) {
        this.profitFactor = profitFactor;
    }

    public double getExpectancy() {
        return expectancy;
    }

    public void setExpectancy(double expectancy) {
        this.expectancy = expectancy;
    }

    public double getTotalReturn() {
        return totalReturn;
    }

    public void setTotalReturn(double totalReturn) {
        this.totalReturn = totalReturn;
    }

    public List<ClusterWarning> getBehavioralWarnings() {
        return behavioralWarnings;
    }

    public void setBehavioralWarnings(List<ClusterWarning> behavioralWarnings) {
        this.behavioralWarnings = behavioralWarnings;
    }

    public double getWorstTradeAmount() {
        return worstTradeAmount;
    }

    public void setWorstTradeAmount(double worstTradeAmount) {
        this.worstTradeAmount = worstTradeAmount;
    }
}