package com.nepse.tracker.controller;

import com.nepse.tracker.dto.PortfolioStockDto;
import com.nepse.tracker.dto.TaxOptimizationAlertDto;
import com.nepse.tracker.entity.Transaction;
import com.nepse.tracker.repository.TransactionRepository;
import com.nepse.tracker.service.CgtOptimizationService;
import com.nepse.tracker.service.PortfolioService;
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

    public AnalysisRestController(CgtOptimizationService cgtOptimizationService,
                                  PortfolioService portfolioService,
                                  TransactionRepository transactionRepo) {
        this.cgtOptimizationService = cgtOptimizationService;
        this.portfolioService = portfolioService;
        this.transactionRepo = transactionRepo;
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

    // 3. Behavioral Trading Journal
    @GetMapping("/journal/{portfolioId}")
    public ResponseEntity<List<Transaction>> getTradingJournal(@PathVariable Long portfolioId) {
        List<Transaction> journal = transactionRepo.findByPortfolioId(portfolioId);

        // Sort from newest to oldest
        journal.sort((a, b) -> b.getTransactionDate().compareTo(a.getTransactionDate()));

        return ResponseEntity.ok(journal);
    }
}