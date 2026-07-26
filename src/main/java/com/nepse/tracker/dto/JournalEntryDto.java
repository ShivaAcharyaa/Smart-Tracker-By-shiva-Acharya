package com.nepse.tracker.dto;
import java.time.LocalDate;

public class JournalEntryDto {
    private Long id;
    private LocalDate transactionDate;
    private String stockSymbol;
    private String type;
    private int quantity;
    private double price;
    private String tradeRationale;
    private Double realizedPL; // Will be null for BUYs, filled for SELLs

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }
    public String getStockSymbol() { return stockSymbol; }
    public void setStockSymbol(String stockSymbol) { this.stockSymbol = stockSymbol; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getTradeRationale() { return tradeRationale; }
    public void setTradeRationale(String tradeRationale) { this.tradeRationale = tradeRationale; }
    public Double getRealizedPL() { return realizedPL; }
    public void setRealizedPL(Double realizedPL) { this.realizedPL = realizedPL; }
}