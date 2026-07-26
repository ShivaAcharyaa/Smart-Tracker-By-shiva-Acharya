package com.nepse.tracker.dto;

import lombok.Data;

@Data
public class SectorSummaryDto {
    private String sector;
    private Double turnover;
    private Double volume;
    private Integer transactions;


}