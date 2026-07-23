package com.nepse.tracker.service;

import com.nepse.tracker.dto.StockSummaryDto;
import com.nepse.tracker.dto.TaxOptimizationAlertDto;
import com.nepse.tracker.dto.TransactionLot;
import com.nepse.tracker.entity.Transaction;
import com.nepse.tracker.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class CgtOptimizationService {

    private final TransactionRepository transactionRepo;
    private final LiveMarketDataService liveMarketDataService;

    // Trigger the alert if the stock is within 45 days of becoming long-term
    private static final int ALERT_THRESHOLD_DAYS = 45;
    private static final int LONG_TERM_DAYS = 365;

    public CgtOptimizationService(TransactionRepository transactionRepo, LiveMarketDataService liveMarketDataService) {
        this.transactionRepo = transactionRepo;
        this.liveMarketDataService = liveMarketDataService;
    }

    public List<TaxOptimizationAlertDto> runTaxOptimization(Long portfolioId) {
        List<Transaction> allTransactions = transactionRepo.findByPortfolioIdOrderByTransactionDateAsc(portfolioId);
        List<StockSummaryDto> liveMarket = liveMarketDataService.fetchLiveStocks();

        // 1. Run FIFO Algorithm to find currently held shares (Active Lots)
        Map<String, Queue<TransactionLot>> activeHoldings = calculateFifoLots(allTransactions);

        List<TaxOptimizationAlertDto> alerts = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 2. Evaluate each active holding for tax optimization
        for (Map.Entry<String, Queue<TransactionLot>> entry : activeHoldings.entrySet()) {
            String symbol = entry.getKey();
            Queue<TransactionLot> lots = entry.getValue();

            // Get live price for this stock
            BigDecimal ltp = liveMarket.stream()
                    .filter(s -> s.getSymbol().equalsIgnoreCase(symbol))
                    .findFirst()
                    .map(s -> BigDecimal.valueOf(s.getLtp()))
                    .orElse(BigDecimal.ZERO);

            if (ltp.compareTo(BigDecimal.ZERO) == 0) continue;

            for (TransactionLot lot : lots) {
                int daysHeld = (int) ChronoUnit.DAYS.between(lot.getBuyDate(), today);
                BigDecimal buyPrice = lot.getBuyPrice();

                // Rule 1: Is it inside the 45-day window? (320 to 364 days old)
                if (daysHeld < LONG_TERM_DAYS && (LONG_TERM_DAYS - daysHeld) <= ALERT_THRESHOLD_DAYS) {

                    // Rule 2: Is it in profit?
                    if (ltp.compareTo(buyPrice) > 0) {

                        BigDecimal qty = BigDecimal.valueOf(lot.getRemainingQuantity());
                        BigDecimal profit = ltp.subtract(buyPrice).multiply(qty);

                        // Note: Ensure these decimals match the current 2026 Nepal budget rates (e.g., 0.10 and 0.075)
                        BigDecimal shortTermTax = profit.multiply(BigDecimal.valueOf(0.10));
                        BigDecimal longTermTax = profit.multiply(BigDecimal.valueOf(0.075));
                        BigDecimal savings = shortTermTax.subtract(longTermTax).setScale(2, RoundingMode.HALF_UP);

                        int daysRemaining = LONG_TERM_DAYS - daysHeld;

                        String message = String.format(
                                "Wait! You have held %d units of %s for %d days. If you hold for %d more days, your CGT drops to 7.5%%, saving you Rs. %s.",
                                lot.getRemainingQuantity(), symbol, daysHeld, daysRemaining, savings.toPlainString()
                        );

                        alerts.add(TaxOptimizationAlertDto.builder()
                                .symbol(symbol)
                                .eligibleQuantity(lot.getRemainingQuantity())
                                .daysHeld(daysHeld)
                                .daysRemaining(daysRemaining)
                                .projectedSavings(savings)
                                .alertMessage(message)
                                .build());
                    }
                }
            }
        }


        // Sort alerts so the biggest tax savings appear first
        alerts.sort((a, b) -> b.getProjectedSavings().compareTo(a.getProjectedSavings()));
        return alerts;
    }

    /**
     * INDUSTRY STANDARD FIFO ALGORITHM
     * Matches SELL transactions against the oldest BUY transactions.
     */
    private Map<String, Queue<TransactionLot>> calculateFifoLots(List<Transaction> transactions) {
        Map<String, Queue<TransactionLot>> lotMap = new HashMap<>();

        for (Transaction t : transactions) {
            String symbol = t.getStockSymbol();
            lotMap.putIfAbsent(symbol, new LinkedList<>());

            if ("BUY".equalsIgnoreCase(t.getType())) {
                lotMap.get(symbol).add(new TransactionLot(
                        symbol,
                        t.getTransactionDate(),
                        BigDecimal.valueOf(t.getPrice()),
                        t.getQuantity()
                ));
            } else if ("SELL".equalsIgnoreCase(t.getType())) {
                int sellQty = t.getQuantity();
                Queue<TransactionLot> buyLots = lotMap.get(symbol);

                while (sellQty > 0 && !buyLots.isEmpty()) {
                    TransactionLot oldestLot = buyLots.peek();
                    if (oldestLot.getRemainingQuantity() <= sellQty) {
                        // We sold this entire lot, remove it from the queue
                        sellQty -= oldestLot.getRemainingQuantity();
                        buyLots.poll();
                    } else {
                        // We sold part of this lot, update remaining quantity
                        oldestLot.setRemainingQuantity(oldestLot.getRemainingQuantity() - sellQty);
                        sellQty = 0;
                    }
                }
            }
        }
        return lotMap;
    }
}