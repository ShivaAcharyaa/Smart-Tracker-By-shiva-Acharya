package com.nepse.tracker.dto;
import java.util.List;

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

    // Getters and Setters
    public double getLifetimeInvestment() { return lifetimeInvestment; }
    public void setLifetimeInvestment(double lifetimeInvestment) { this.lifetimeInvestment = lifetimeInvestment; }
    public double getLifetimeRealizedPL() { return lifetimeRealizedPL; }
    public void setLifetimeRealizedPL(double lifetimeRealizedPL) { this.lifetimeRealizedPL = lifetimeRealizedPL; }

    public String getBestRationale() { return bestRationale; }
    public void setBestRationale(String bestRationale) { this.bestRationale = bestRationale; }
    public double getBestRationaleProfit() { return bestRationaleProfit; }
    public void setBestRationaleProfit(double bestRationaleProfit) { this.bestRationaleProfit = bestRationaleProfit; }
    public String getWorstRationale() { return worstRationale; }
    public void setWorstRationale(String worstRationale) { this.worstRationale = worstRationale; }
    public double getWorstRationaleLoss() { return worstRationaleLoss; }
    public void setWorstRationaleLoss(double worstRationaleLoss) { this.worstRationaleLoss = worstRationaleLoss; }

    public String getBestSector() { return bestSector; }
    public void setBestSector(String bestSector) { this.bestSector = bestSector; }
    public double getBestSectorProfit() { return bestSectorProfit; }
    public void setBestSectorProfit(double bestSectorProfit) { this.bestSectorProfit = bestSectorProfit; }
    public String getWorstSector() { return worstSector; }
    public void setWorstSector(String worstSector) { this.worstSector = worstSector; }
    public double getWorstSectorLoss() { return worstSectorLoss; }
    public void setWorstSectorLoss(double worstSectorLoss) { this.worstSectorLoss = worstSectorLoss; }

    public List<JournalEntryDto> getEntries() { return entries; }
    public void setEntries(List<JournalEntryDto> entries) { this.entries = entries; }
}