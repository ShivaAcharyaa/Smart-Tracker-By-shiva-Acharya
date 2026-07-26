package com.nepse.tracker.controller;

import com.nepse.tracker.dto.PortfolioStockDto;
import com.nepse.tracker.dto.TaxOptimizationAlertDto;
import com.nepse.tracker.dto.TradePerformanceDto;
import com.nepse.tracker.dto.JournalDto;
import com.nepse.tracker.entity.Transaction;
import com.nepse.tracker.repository.TransactionRepository;
import com.nepse.tracker.service.CgtOptimizationService;
import com.nepse.tracker.service.PortfolioService;
import com.nepse.tracker.service.TradePerformanceService;
import com.nepse.tracker.service.JournalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisRestController {

    private final CgtOptimizationService cgtOptimizationService;
    private final PortfolioService portfolioService;
    private final TransactionRepository transactionRepo;
    private final TradePerformanceService tradePerformanceService;
    private final JournalService journalService;

    // Single constructor injecting all 5 dependencies
    public AnalysisRestController(CgtOptimizationService cgtOptimizationService,
                                  PortfolioService portfolioService,
                                  TransactionRepository transactionRepo,
                                  TradePerformanceService tradePerformanceService,
                                  JournalService journalService) {
        this.cgtOptimizationService = cgtOptimizationService;
        this.portfolioService = portfolioService;
        this.transactionRepo = transactionRepo;
        this.tradePerformanceService = tradePerformanceService;
        this.journalService = journalService;
    }

    // 1. CGT Optimizer Algorithm
    @GetMapping("/cgt-optimizer/{portfolioId}")
    public ResponseEntity<List<TaxOptimizationAlertDto>> getCgtAlerts(@PathVariable Long portfolioId) {
        List<TaxOptimizationAlertDto> alerts = cgtOptimizationService.runTaxOptimization(portfolioId);
        return ResponseEntity.ok(alerts);
    }

    // 2. Dynamic Risk & Averaging Engine
    @GetMapping("/risk-engine/{portfolioId}")
    public ResponseEntity<List<PortfolioStockDto>> getRiskAnalysis(@PathVariable Long portfolioId) {
        List<PortfolioStockDto> stocksAtRisk = new ArrayList<>();
        List<PortfolioStockDto> analyzedStocks = portfolioService.getPortfolioAnalysis(portfolioId);

        for (PortfolioStockDto stock : analyzedStocks) {
            if (stock.isRiskFlagged()) {
                stocksAtRisk.add(stock);
            }
        }
        return ResponseEntity.ok(stocksAtRisk);
    }

    // 3. Behavioral Trading Journal (UPDATED)
    @GetMapping("/journal/{portfolioId}")
    public ResponseEntity<JournalDto> getTradingJournal(@PathVariable Long portfolioId) {
        JournalDto journalData = journalService.getJournalSummary(portfolioId);
        return ResponseEntity.ok(journalData);
    }

    // 4. K-Means Trade Performance Matrix
    @GetMapping("/performance-matrix/{portfolioId}")
    public ResponseEntity<TradePerformanceDto> getPerformanceMatrix(@PathVariable Long portfolioId) {
        TradePerformanceDto performance = tradePerformanceService.analyzePerformance(portfolioId);
        return ResponseEntity.ok(performance);
    }
}