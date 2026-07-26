package com.nepse.tracker.service;

import com.nepse.tracker.dto.MarketTrendAnalysisDto;
import com.nepse.tracker.dto.PortfolioStockDto;
import com.nepse.tracker.entity.NepseDailySummary;
import com.nepse.tracker.repository.NepseDailySummaryRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class MarketTrendAnalysisService {

    private final NepseDailySummaryRepository summaryRepo;
    private final PortfolioService portfolioService;

    public MarketTrendAnalysisService(NepseDailySummaryRepository summaryRepo, PortfolioService portfolioService) {
        this.summaryRepo = summaryRepo;
        this.portfolioService = portfolioService;
    }

    public MarketTrendAnalysisDto analyzeMarketAndDiversification(Long portfolioId) {
        MarketTrendAnalysisDto dto = new MarketTrendAnalysisDto();

        // =========================================================
        // 1. HERFINDAHL-HIRSCHMAN INDEX (HHI) CONCENTRATION
        // =========================================================
        List<PortfolioStockDto> stocks = portfolioService.getPortfolioAnalysis(portfolioId);
        if (stocks != null && !stocks.isEmpty()) {

            double totalPortfolioValue = stocks.stream()
                    .mapToDouble(s -> BigDecimal.valueOf(s.getUnits()).multiply(s.getLtp()).doubleValue())
                    .sum();

            if (totalPortfolioValue > 0) {
                Map<String, Double> sectorValues = new HashMap<>();
                for (PortfolioStockDto stock : stocks) {
                    String sector = (stock.getSector() != null && !stock.getSector().isBlank()) ? stock.getSector() : "General Equity";
                    double val = BigDecimal.valueOf(stock.getUnits()).multiply(stock.getLtp()).doubleValue();
                    sectorValues.put(sector, sectorValues.getOrDefault(sector, 0.0) + val);
                }

                String heaviestSector = "None";
                double maxVal = 0.0;
                double hhiSum = 0.0;

                for (Map.Entry<String, Double> entry : sectorValues.entrySet()) {
                    double weightDecimal = entry.getValue() / totalPortfolioValue;
                    hhiSum += Math.pow(weightDecimal, 2);

                    if (entry.getValue() > maxVal) {
                        maxVal = entry.getValue();
                        heaviestSector = entry.getKey();
                    }
                }

                dto.setHhiScore(Math.round(hhiSum * 100.0) / 100.0);
                dto.setHeaviestSector(heaviestSector);
                dto.setHeaviestSectorPercent(Math.round((maxVal / totalPortfolioValue) * 1000.0) / 10.0);

                if (hhiSum > 0.25 || (maxVal / totalPortfolioValue) >= 0.40) {
                    dto.setHhiRiskLevel("High Concentration Risk");
                } else if (hhiSum > 0.15) {
                    dto.setHhiRiskLevel("Moderate Risk");
                } else {
                    dto.setHhiRiskLevel("Optimal Diversification");
                }
            }
        } else {
            dto.setHhiScore(0.0);
            dto.setHhiRiskLevel("No Active Holdings");
            dto.setHeaviestSector("None");
            dto.setHeaviestSectorPercent(0.0);
        }

        // =========================================================
        // 2. 15-DAY MOVING AVERAGE & DYNAMIC DIVERGENCE ENGINE
        // =========================================================
        List<NepseDailySummary> history = summaryRepo.findTop20ByOrderBySummaryDateDesc();

        if (history.size() < 5) {
            dto.setIndexChangePercent(0.0);
            dto.setTurnoverChangePercent(0.0);
            dto.setTrendState("NEUTRAL");
            dto.setDiagnosisTitle("Awaiting Market History");
            dto.setRecommendationMessage("Requires at least 5 to 15 days of historical data to compute moving averages.");
            return dto;
        }

        int sampleSize = Math.min(15, history.size());
        List<NepseDailySummary> workingWindow = history.subList(0, sampleSize);

        // A. Compute 15-Day Baseline Averages (Includes all middle days!)
        double total15DayTurnoverSum = workingWindow.stream().mapToDouble(NepseDailySummary::getTotalTurnover).sum();
        double total15DayIndexSum = workingWindow.stream().mapToDouble(NepseDailySummary::getNepseIndex).sum();

        double avg15DayTurnover = total15DayTurnoverSum / sampleSize;
        double avg15DayIndex = total15DayIndexSum / sampleSize;

        // B. Compute Recent 3-Day Momentum Averages
        int recentSize = Math.min(3, workingWindow.size());
        List<NepseDailySummary> recentWindow = workingWindow.subList(0, recentSize);

        double recent3DayTurnoverAvg = recentWindow.stream().mapToDouble(NepseDailySummary::getTotalTurnover).sum() / recentSize;
        double recent3DayIndexAvg = recentWindow.stream().mapToDouble(NepseDailySummary::getNepseIndex).sum() / recentSize;

        // C. Compute Percentage Divergence vs 15-Day Moving Baseline
        double indexDeltaPct = ((recent3DayIndexAvg - avg15DayIndex) / avg15DayIndex) * 100.0;
        double turnoverDeltaPct = ((recent3DayTurnoverAvg - avg15DayTurnover) / avg15DayTurnover) * 100.0;

        dto.setIndexChangePercent(Math.round(indexDeltaPct * 10.0) / 10.0);
        dto.setTurnoverChangePercent(Math.round(turnoverDeltaPct * 10.0) / 10.0);

        // =========================================================
        // 3. DYNAMIC TEXT GENERATOR
        // =========================================================
        String priceWord = indexDeltaPct >= 0 ? "increasing" : "declining";
        String volumeWord;

        if (turnoverDeltaPct > 20.0) {
            volumeWord = "surging rapidly";
        } else if (turnoverDeltaPct >= 0.0) {
            volumeWord = "gradually increasing";
        } else if (turnoverDeltaPct > -20.0) {
            volumeWord = "gradually decreasing";
        } else {
            volumeWord = "drying up severely";
        }

        // D. Construct Dynamic Output Messages
        if (indexDeltaPct >= 0 && turnoverDeltaPct >= 0) {
            dto.setTrendState("BULLISH_ACCUMULATION");
            dto.setDiagnosisTitle("Healthy Bullish Trend (+ Turnover)");
            dto.setRecommendationMessage(String.format(
                    "NEPSE index is %s (+%.1f%% vs 15-day avg) alongside %s market volume (+%.1f%%). Buyer conviction is strong. Favorable environment for swing trading.",
                    priceWord, Math.abs(dto.getIndexChangePercent()), volumeWord, dto.getTurnoverChangePercent()
            ));

        } else if (indexDeltaPct >= 0 && turnoverDeltaPct < 0) {
            dto.setTrendState("BEARISH_DIVERGENCE");
            dto.setDiagnosisTitle("Volume Divergence Warning");
            dto.setRecommendationMessage(String.format(
                    "NEPSE index is %s (+%.1f%% vs 15-day avg), but market turnover is %s (%.1f%% momentum). Momentum is weakening—consider taking partial profits.",
                    priceWord, Math.abs(dto.getIndexChangePercent()), volumeWord, dto.getTurnoverChangePercent()
            ));

        } else if (indexDeltaPct < 0 && turnoverDeltaPct >= 0) {
            dto.setTrendState("DISTRIBUTION");
            dto.setDiagnosisTitle("Institutional Selling Pressure");
            dto.setRecommendationMessage(String.format(
                    "NEPSE index is %s (-%.1f%% vs 15-day avg) on %s market turnover (+%.1f%%). Selling pressure detected—tighten Stop Loss levels.",
                    priceWord, Math.abs(dto.getIndexChangePercent()), volumeWord, dto.getTurnoverChangePercent()
            ));

        } else {
            dto.setTrendState("LIQUIDITY_DRYING");
            dto.setDiagnosisTitle("Liquidity Trap / Volume Dry-Up");
            dto.setRecommendationMessage(String.format(
                    "NEPSE index is %s (-%.1f%% vs 15-day avg) and total market turnover is %s (%.1f%%). Capital is trapped in low-liquidity zones—avoid over-concentrating in %s.",
                    priceWord, Math.abs(dto.getIndexChangePercent()), volumeWord, dto.getTurnoverChangePercent(), dto.getHeaviestSector()
            ));
        }

        return dto;
    }
}