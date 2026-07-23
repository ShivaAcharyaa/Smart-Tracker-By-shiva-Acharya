package com.nepse.tracker.dto;

public class StockSummaryDto {

    private String symbol;
    private String companyName;
    private String sector;

    private double ltp;
    private double openPrice;
    private double highPrice;
    private double lowPrice;
    private double previousClose;

    private double change;
    private double percentChange;

    private double volume;
    private double turnover;

    // --- EXPLICIT GETTERS AND SETTERS ---
    // These guarantee Spring Boot will pass the data to your frontend

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public double getLtp() { return ltp; }
    public void setLtp(double ltp) { this.ltp = ltp; }

    public double getOpenPrice() { return openPrice; }
    public void setOpenPrice(double openPrice) { this.openPrice = openPrice; }

    public double getHighPrice() { return highPrice; }
    public void setHighPrice(double highPrice) { this.highPrice = highPrice; }

    public double getLowPrice() { return lowPrice; }
    public void setLowPrice(double lowPrice) { this.lowPrice = lowPrice; }

    public double getPreviousClose() { return previousClose; }
    public void setPreviousClose(double previousClose) { this.previousClose = previousClose; }

    public double getChange() { return change; }
    public void setChange(double change) { this.change = change; }

    public double getPercentChange() { return percentChange; }
    public void setPercentChange(double percentChange) { this.percentChange = percentChange; }

    public double getVolume() { return volume; }
    public void setVolume(double volume) { this.volume = volume; }

    public double getTurnover() { return turnover; }
    public void setTurnover(double turnover) { this.turnover = turnover; }
}