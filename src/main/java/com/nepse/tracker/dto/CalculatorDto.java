package com.nepse.tracker.dto;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class CalculatorDto {
    public String mode; // "buy" or "sell"
    public int qty;
    public BigDecimal price;
    public BigDecimal wacc;
    public BigDecimal cgtRate;

    // Response Fields
    public BigDecimal totalAmount;
    public BigDecimal commission;
    public BigDecimal sebonFee;
    public BigDecimal dpCharge = BigDecimal.valueOf(25.00);
    public BigDecimal cgtAmount;
    public BigDecimal netProfit;
    public BigDecimal costPerShare;
    public BigDecimal finalAmount;
}