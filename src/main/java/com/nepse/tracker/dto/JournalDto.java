package com.nepse.tracker.dto;
import lombok.Data;

import java.util.List;
@Data
public class JournalDto {
    private double lifetimeInvestment;
    private double lifetimeRealizedPL;

    // New Analytical Fields
    private String bestRationale;
    private double bestRationaleProfit;
    private String worstRationale;
    private double worstRationaleLoss;

    private String bestSector;
    private double bestSectorProfit;
    private String worstSector;
    private double worstSectorLoss;

    private List<JournalEntryDto> entries;


}