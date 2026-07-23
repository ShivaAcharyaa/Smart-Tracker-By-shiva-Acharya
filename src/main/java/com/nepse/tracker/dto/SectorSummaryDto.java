package com.nepse.tracker.dto;

public class SectorSummaryDto {
    private String sector;
    private Double turnover;
    private Double volume;
    private Integer transactions;

    // Getters and Setters
    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public Double getTurnover() { return turnover; }
    public void setTurnover(Double turnover) { this.turnover = turnover; }

    public Double getVolume() { return volume; }
    public void setVolume(Double volume) { this.volume = volume; }

    public Integer getTransactions() { return transactions; }
    public void setTransactions(Integer transactions) { this.transactions = transactions; }
}