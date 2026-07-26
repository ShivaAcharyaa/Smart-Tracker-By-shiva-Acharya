package com.nepse.tracker.dto;

import lombok.Data;

@Data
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


}