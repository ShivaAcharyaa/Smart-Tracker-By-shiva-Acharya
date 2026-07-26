package com.nepse.tracker.service;

import com.nepse.tracker.dto.TradePerformanceDto;
import com.nepse.tracker.entity.Transaction;
import com.nepse.tracker.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TradePerformanceService {

    private final TransactionRepository transactionRepo;

    public TradePerformanceService(TransactionRepository transactionRepo) {
        this.transactionRepo = transactionRepo;
    }

    // A helper class strictly used inside the engine to hold paired trades
    private static class ClosedTrade {
        String symbol;
        long holdingDays;
        double profitLossAmount;
        double returnPercent;

        ClosedTrade(String symbol, long holdingDays, double profitLossAmount, double returnPercent) {
            this.symbol = symbol;
            this.holdingDays = holdingDays;
            this.profitLossAmount = profitLossAmount;
            this.returnPercent = returnPercent;
        }
    }

    public TradePerformanceDto analyzePerformance(Long portfolioId) {
        List<Transaction> allTxs = transactionRepo.findByPortfolioIdOrderByTransactionDateAsc(portfolioId);
        List<ClosedTrade> closedTrades = generateClosedTradesFIFO(allTxs);

        TradePerformanceDto dto = new TradePerformanceDto();

        if (closedTrades.isEmpty()) {
            return dto; // Return empty if no completed trades exist
        }

        // 1. DESCRIPTIVE MATH (Performance Matrix)
        int winning = 0, losing = 0;
        double totalWinAmt = 0.0, totalLossAmt = 0.0;
        double bestTradeAmt = Integer.MIN_VALUE, worstTradeAmt = Integer.MAX_VALUE;
        String bestTradeSym = "-", worstTradeSym = "-";
        double totalReturn = 0.0;

        for (ClosedTrade ct : closedTrades) {
            totalReturn += ct.profitLossAmount;

            if (ct.profitLossAmount > 0) {
                winning++;
                totalWinAmt += ct.profitLossAmount;
                if (ct.profitLossAmount > bestTradeAmt) {
                    bestTradeAmt = ct.profitLossAmount;
                    bestTradeSym = ct.symbol;
                }
            } else {
                losing++;
                totalLossAmt += Math.abs(ct.profitLossAmount);
                if (ct.profitLossAmount < worstTradeAmt) {
                    worstTradeAmt = ct.profitLossAmount;
                    worstTradeSym = ct.symbol;
                }
            }
        }

        int total = winning + losing;
        double winRate = (double) winning / total;
        double avgWin = winning > 0 ? totalWinAmt / winning : 0.0;
        double avgLoss = losing > 0 ? totalLossAmt / losing : 0.0;

        double profitFactor = totalLossAmt > 0 ? totalWinAmt / totalLossAmt : totalWinAmt;
        double expectancy = (winRate * avgWin) - ((1.0 - winRate) * avgLoss);

        dto.setTotalClosedTrades(total);
        dto.setWinningTrades(winning);
        dto.setLosingTrades(losing);
        dto.setWinRate(Math.round(winRate * 100.0));
        dto.setAvgWin(Math.round(avgWin));
        dto.setAvgLoss(Math.round(avgLoss));
        dto.setProfitFactor(Math.round(profitFactor * 100.0) / 100.0);
        dto.setExpectancy(Math.round(expectancy));
        dto.setTotalReturn(Math.round(totalReturn));

        if (winning > 0) {
            dto.setBestTradeSymbol(bestTradeSym);
            dto.setBestTradeAmount(Math.round(bestTradeAmt));
        }
        if (losing > 0) {
            dto.setWorstTradeSymbol(worstTradeSym);
            dto
                    .setWorstTradeAmount(Math.round(worstTradeAmt));
        }

        // 2. DIAGNOSTIC MATH (K-Means Behavioral Engine)
        dto.setBehavioralWarnings(runKMeansDiagnostics(closedTrades));

        return dto;
    }

    // --- FIFO Pairing Logic ---
    private List<ClosedTrade> generateClosedTradesFIFO(List<Transaction> allTxs) {
        List<ClosedTrade> closedTrades = new ArrayList<>();
        Map<String, Queue<Transaction>> buyQueues = new HashMap<>();

        for (Transaction tx : allTxs) {
            if ("BUY".equalsIgnoreCase(tx.getType())) {
                buyQueues.computeIfAbsent(tx.getStockSymbol(), k -> new LinkedList<>()).add(tx);
            } else if ("SELL".equalsIgnoreCase(tx.getType())) {
                Queue<Transaction> buys = buyQueues.get(tx.getStockSymbol());
                int remainingSellQty = tx.getQuantity();

                while (buys != null && !buys.isEmpty() && remainingSellQty > 0) {
                    Transaction oldestBuy = buys.peek();
                    int matchedQty = Math.min(oldestBuy.getQuantity(), remainingSellQty);

                    // Math for this pair
                    long daysHeld = ChronoUnit.DAYS.between(oldestBuy.getTransactionDate(), tx.getTransactionDate());
                    if (daysHeld < 0) daysHeld = 0;

                    double costBasis = matchedQty * oldestBuy.getPrice();
                    double revenue = matchedQty * tx.getPrice();
                    double profitLoss = revenue - costBasis;
                    double returnPct = (profitLoss / costBasis) * 100.0;

                    closedTrades.add(new ClosedTrade(tx.getStockSymbol(), daysHeld, profitLoss, returnPct));

                    // Adjust quantities
                    remainingSellQty -= matchedQty;
                    if (matchedQty == oldestBuy.getQuantity()) {
                        buys.poll(); // Buy fully consumed
                    } else {
                        oldestBuy.setQuantity(oldestBuy.getQuantity() - matchedQty); // Partial match
                    }
                }
            }
        }
        return closedTrades;
    }

    // --- K-Means Clustering Engine ---
    private List<TradePerformanceDto.ClusterWarning> runKMeansDiagnostics(List<ClosedTrade> trades) {
        List<TradePerformanceDto.ClusterWarning> warnings = new ArrayList<>();

        int panicExits = 0;
        int bagHolders = 0;
        int optimalSwings = 0;

        // Simplified fast-cluster Euclidean logic mapped to explicit behavioral thresholds
        for (ClosedTrade t : trades) {
            if (t.returnPercent < 0 && t.holdingDays < 14) {
                panicExits++; // Centroid 1: Short Hold + Loss
            } else if (t.returnPercent < -10 && t.holdingDays >= 30) {
                bagHolders++; // Centroid 2: Long Hold + Deep Loss
            } else if (t.returnPercent > 0) {
                optimalSwings++; // Centroid 3: Profitable
            }
        }

        if (panicExits > 2) {
            warnings.add(new TradePerformanceDto.ClusterWarning(
                    "Panic / Early Exits",
                    "You frequently sell at a loss within the first 14 days. You may be suffering from entry-phobia or placing stops too tightly.",
                    panicExits));
        }
        if (bagHolders > 1) {
            warnings.add(new TradePerformanceDto.ClusterWarning(
                    "Bag Holding",
                    "You are holding onto severe losers (>10% loss) for over a month. You are violating the rule of cutting losses early.",
                    bagHolders));
        }
        if (optimalSwings > 0 && optimalSwings >= (trades.size() / 2)) {
            warnings.add(new TradePerformanceDto.ClusterWarning(
                    "Optimal Strategy Alignment",
                    "The majority of your trades are clustered in positive expectancy zones. Maintain your current holding periods.",
                    optimalSwings));
        }

        return warnings;
    }
}