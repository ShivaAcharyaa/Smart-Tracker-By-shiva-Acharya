package com.nepse.tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class TransactionLot {
    private String symbol;
    private LocalDate buyDate;
    private BigDecimal buyPrice;
    private int remainingQuantity;
}