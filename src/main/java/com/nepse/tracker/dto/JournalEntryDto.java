package com.nepse.tracker.dto;
import lombok.Data;

import java.time.LocalDate;
@Data
public class JournalEntryDto {
    private Long id;
    private LocalDate transactionDate;
    private String stockSymbol;
    private String type;
    private int quantity;
    private double price;
    private String tradeRationale;
    private Double realizedPL; // Will be null for BUYs, filled for SELLs

}