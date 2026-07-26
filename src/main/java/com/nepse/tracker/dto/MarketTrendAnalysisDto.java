package com.nepse.tracker.dto;

import lombok.Data;

@Data
public class MarketTrendAnalysisDto {

    private double hhiScore;
    private String hhiRiskLevel;
    private String heaviestSector;
    private double heaviestSectorPercent;

    private double indexChangePercent;
    private double turnoverChangePercent;
    private String trendState;
    private String diagnosisTitle;
    private String recommendationMessage;

}