package com.nepse.tracker.service;

import com.nepse.tracker.dto.JournalDto;
import com.nepse.tracker.dto.JournalEntryDto;
import com.nepse.tracker.dto.StockSummaryDto;
import com.nepse.tracker.entity.Transaction;
import com.nepse.tracker.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class JournalService {

    private final TransactionRepository transactionRepo;
    private final LiveMarketDataService liveMarketDataService;

    // Constructor Injection of TransactionRepository & LiveMarketDataService
    public JournalService(TransactionRepository transactionRepo, LiveMarketDataService liveMarketDataService) {
        this.transactionRepo = transactionRepo;
        this.liveMarketDataService = liveMarketDataService;
    }

    private static class BuyLot {
        double price;
        int remainingQty;
        String rationale;

        BuyLot(double price, int remainingQty, String rationale) {
            this.price = price;
            this.remainingQty = remainingQty;
            this.rationale = rationale;
        }
    }

    public JournalDto getJournalSummary(Long portfolioId) {
        List<Transaction> allTxs = transactionRepo.findByPortfolioIdOrderByTransactionDateAsc(portfolioId);

        // 1. Dynamically build Symbol -> Sector map from LiveMarketDataService
        Map<String, String> sectorMap = new HashMap<>();
        try {
            List<StockSummaryDto> liveStocks = liveMarketDataService.fetchLiveStocks();
            if (liveStocks != null) {
                for (StockSummaryDto stock : liveStocks) {
                    if (stock.getSymbol() != null && stock.getSector() != null) {
                        sectorMap.put(stock.getSymbol().trim().toUpperCase(), stock.getSector().trim());
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Failed to build dynamic sector lookup map from live market API: {}", e.getMessage());
        }

        double lifetimeInvestment = 0.0;
        double lifetimeRealizedPL = 0.0;

        List<JournalEntryDto> entries = new ArrayList<>();
        Map<String, Queue<BuyLot>> buyQueues = new HashMap<>();

        Map<String, Double> rationaleProfits = new HashMap<>();
        Map<String, Double> sectorProfits = new HashMap<>();

        for (Transaction tx : allTxs) {
            JournalEntryDto entry = new JournalEntryDto();
            entry.setId(tx.getId());
            entry.setTransactionDate(tx.getTransactionDate());
            entry.setStockSymbol(tx.getStockSymbol());
            entry.setType(tx.getType());
            entry.setQuantity(tx.getQuantity());
            entry.setPrice(tx.getPrice());

            String currentRationale = tx.getTradeRationale() != null ? tx.getTradeRationale() : "Unspecified";
            entry.setTradeRationale(currentRationale);

            if ("BUY".equalsIgnoreCase(tx.getType())) {
                lifetimeInvestment += (tx.getQuantity() * tx.getPrice());

                // Track BUY lot along with its entry rationale
                buyQueues.computeIfAbsent(tx.getStockSymbol(), k -> new LinkedList<>())
                        .add(new BuyLot(tx.getPrice(), tx.getQuantity(), currentRationale));
                entry.setRealizedPL(null);

            } else if ("SELL".equalsIgnoreCase(tx.getType())) {
                Queue<BuyLot> buys = buyQueues.get(tx.getStockSymbol());
                int remainingSellQty = tx.getQuantity();
                double totalSellProfit = 0.0;

                // Lookup sector dynamically using live market API data
                String symbolKey = tx.getStockSymbol() != null ? tx.getStockSymbol().trim().toUpperCase() : "";
                String sector = sectorMap.getOrDefault(symbolKey, "General Equity");

                while (buys != null && !buys.isEmpty() && remainingSellQty > 0) {
                    BuyLot oldestBuy = buys.peek();
                    int matchedQty = Math.min(oldestBuy.remainingQty, remainingSellQty);

                    double lotCostBasis = matchedQty * oldestBuy.price;
                    double lotRevenue = matchedQty * tx.getPrice();
                    double lotProfit = lotRevenue - lotCostBasis;

                    totalSellProfit += lotProfit;

                    // Attribute profit to the BUY rationale and Sector
                    rationaleProfits.put(oldestBuy.rationale, rationaleProfits.getOrDefault(oldestBuy.rationale, 0.0) + lotProfit);
                    sectorProfits.put(sector, sectorProfits.getOrDefault(sector, 0.0) + lotProfit);

                    remainingSellQty -= matchedQty;
                    oldestBuy.remainingQty -= matchedQty;
                    if (oldestBuy.remainingQty == 0) {
                        buys.poll();
                    }
                }

                lifetimeRealizedPL += totalSellProfit;
                entry.setRealizedPL(totalSellProfit);
            }
            entries.add(entry);
        }

        entries.sort((a, b) -> b.getTransactionDate().compareTo(a.getTransactionDate()));

        // Calculate Best & Worst Entry Rationales
        String bestRationale = "None", worstRationale = "None";
        double maxRationaleProfit = 0.0, maxRationaleLoss = 0.0;
        for (Map.Entry<String, Double> r : rationaleProfits.entrySet()) {
            if (r.getValue() > maxRationaleProfit) { maxRationaleProfit = r.getValue(); bestRationale = r.getKey(); }
            if (r.getValue() < maxRationaleLoss) { maxRationaleLoss = r.getValue(); worstRationale = r.getKey(); }
        }

        // Calculate Best & Worst Sectors
        String bestSector = "None", worstSector = "None";
        double maxSectorProfit = 0.0, maxSectorLoss = 0.0;
        for (Map.Entry<String, Double> s : sectorProfits.entrySet()) {
            if (s.getValue() > maxSectorProfit) { maxSectorProfit = s.getValue(); bestSector = s.getKey(); }
            if (s.getValue() < maxSectorLoss) { maxSectorLoss = s.getValue(); worstSector = s.getKey(); }
        }

        JournalDto summary = new JournalDto();
        summary.setLifetimeInvestment(Math.round(lifetimeInvestment * 100.0) / 100.0);
        summary.setLifetimeRealizedPL(Math.round(lifetimeRealizedPL * 100.0) / 100.0);
        summary.setBestRationale(bestRationale);
        summary.setBestRationaleProfit(Math.round(maxRationaleProfit * 100.0) / 100.0);
        summary.setWorstRationale(worstRationale);
        summary.setWorstRationaleLoss(Math.round(maxRationaleLoss * 100.0) / 100.0);
        summary.setBestSector(bestSector);
        summary.setBestSectorProfit(Math.round(maxSectorProfit * 100.0) / 100.0);
        summary.setWorstSector(worstSector);
        summary.setWorstSectorLoss(Math.round(maxSectorLoss * 100.0) / 100.0);
        summary.setEntries(entries);

        return summary;
    }
}