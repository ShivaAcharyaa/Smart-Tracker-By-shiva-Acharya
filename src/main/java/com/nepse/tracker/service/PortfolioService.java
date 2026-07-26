package com.nepse.tracker.service;

import com.nepse.tracker.dto.PortfolioStockDto;
import com.nepse.tracker.dto.PortfolioTotalsDto;
import com.nepse.tracker.dto.StockSummaryDto;
import com.nepse.tracker.entity.Portfolio;
import com.nepse.tracker.entity.Transaction;
import com.nepse.tracker.repository.PortfolioRepository;
import com.nepse.tracker.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class PortfolioService {

    @Autowired private TransactionRepository transactionRepo;
    @Autowired private PortfolioRepository portfolioRepo;
    @Autowired private LiveMarketDataService marketDataService;

    public List<Portfolio> getUserPortfolios(String email) {
        return portfolioRepo.findByUserEmail(email);
    }

    public List<PortfolioStockDto> getPortfolioAnalysis(Long portfolioId) {
        List<Transaction> transactions = transactionRepo.findByPortfolioId(portfolioId);
        List<StockSummaryDto> liveMarket = marketDataService.fetchLiveStocks();
        Map<String, PortfolioStockDto> stockMap = new HashMap<>();

        // 1. Process Historical Transactions (Calculate Units and WACC)
        for (Transaction t : transactions) {
            stockMap.putIfAbsent(t.getStockSymbol(), new PortfolioStockDto());
            PortfolioStockDto dto = stockMap.get(t.getStockSymbol());
            dto.setSymbol(t.getStockSymbol());

            BigDecimal txPrice = BigDecimal.valueOf(t.getPrice());
            int txQty = t.getQuantity();

            if ("BUY".equalsIgnoreCase(t.getType())) {
                BigDecimal currentUnits = BigDecimal.valueOf(dto.getUnits());
                BigDecimal previousTotalCost = dto.getWacc().multiply(currentUnits);
                BigDecimal newTransactionCost = txPrice.multiply(BigDecimal.valueOf(txQty));

                int newTotalUnits = dto.getUnits() + txQty;
                dto.setUnits(newTotalUnits);

                if (newTotalUnits > 0) {
                    BigDecimal newWacc = previousTotalCost.add(newTransactionCost)
                            .divide(BigDecimal.valueOf(newTotalUnits), 4, RoundingMode.HALF_UP);
                    dto.setWacc(newWacc);
                }
            } else if ("SELL".equalsIgnoreCase(t.getType())) {
                // Reduces units for the Partial Sell feature, leaving WACC intact!
                dto.setUnits(dto.getUnits() - txQty);
            }
        }

        List<PortfolioStockDto> result = new ArrayList<>();

        // 2. Core Portfolio Calculations based on Live Data
        for (PortfolioStockDto dto : stockMap.values()) {
            if (dto.getUnits() > 0) {
                StockSummaryDto liveData = liveMarket.stream()
                        .filter(s -> s.getSymbol().equalsIgnoreCase(dto.getSymbol()))
                        .findFirst().orElse(new StockSummaryDto());

                // ---> THE FIX: MAPPING THE SECTOR FROM THE API TO YOUR DTO <---
                dto.setSector(liveData.getSector() != null ? liveData.getSector() : "General Equity");

                BigDecimal ltp = BigDecimal.valueOf(liveData.getLtp());
                BigDecimal prevClose = BigDecimal.valueOf(liveData.getPreviousClose());
                BigDecimal units = BigDecimal.valueOf(dto.getUnits());

                dto.setLtp(ltp);
                dto.setLtpChange(BigDecimal.valueOf(liveData.getChange()));
                dto.setLtpPercentChange(BigDecimal.valueOf(liveData.getPercentChange()));

                // Investment & Receivable
                BigDecimal investment = dto.getWacc().multiply(units);
                BigDecimal receivable = ltp.multiply(units);
                dto.setInvestment(investment);
                dto.setReceivableAmount(receivable);

                // Unrealized Profit/Loss (Only declared ONCE)
                BigDecimal unrealized = receivable.subtract(investment);
                dto.setUnrealizedLossGain(unrealized);

                if (investment.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal percent = unrealized.divide(investment, 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100));
                    dto.setLossGainPercent(percent);

                    // ==========================================
                    // 1. DYNAMIC RISK & AVERAGING ENGINE
                    // ==========================================
                    if (percent.compareTo(BigDecimal.valueOf(-10.0)) <= 0) {
                        dto.setRiskFlagged(true);
                        // Suggestion: Double the position at the current live price
                        dto.setSuggestedAveragingUnits(dto.getUnits());

                        // Note: Ensure setSuggestedAveragingPrice exists in PortfolioStockDto if you keep this line
                        // dto.setSuggestedAveragingPrice(ltp);

                        // Math: (Old Total Investment + New Investment) / (Old Units + New Units)
                        BigDecimal newInvestment = ltp.multiply(units);
                        BigDecimal combinedCost = investment.add(newInvestment);
                        BigDecimal newWacc = combinedCost.divide(units.multiply(BigDecimal.valueOf(2)), 4, RoundingMode.HALF_UP);

                        dto.setExpectedNewWacc(newWacc);
                    } else {
                        dto.setRiskFlagged(false);
                    }
                }
                // Today's Profit/Loss
                if (prevClose.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal todaysProfit = ltp.subtract(prevClose).multiply(units);
                    dto.setTodaysProfit(todaysProfit);

                    // Note: Ensure setPreviousCloseTotalValue exists in PortfolioStockDto if you keep this line
                    // dto.setPreviousCloseTotalValue(prevClose.multiply(units));
                }

                result.add(dto);
            }
        }
        return result;
    }

    // FIXED: The method that creates the portfolio and handles uniqueness validation
    public void createPortfolio(String name, String userEmail) {
        // 1. The Validation Logic
        if (portfolioRepo.existsByNameIgnoreCaseAndUserEmail(name, userEmail)) {
            throw new IllegalArgumentException("A portfolio with the name '" + name + "' already exists!");
        }

        // 2. The actual save logic
        Portfolio portfolio = new Portfolio();
        portfolio.setName(name);
        portfolio.setUserEmail(userEmail); // Ties it to your account

        portfolioRepo.save(portfolio);
    }

    // 3. Updated Method to aggregate both Daily and OVERALL P/L for the UI Header
    public PortfolioTotalsDto getPortfolioTotals(List<PortfolioStockDto> stocks) {
        PortfolioTotalsDto totals = new PortfolioTotalsDto();

        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal totalTodaysProfit = BigDecimal.ZERO;
        BigDecimal totalPreviousCloseValue = BigDecimal.ZERO;
        BigDecimal totalInvestment = BigDecimal.ZERO;

        for (PortfolioStockDto stock : stocks) {
            totalValue = totalValue.add(stock.getReceivableAmount());
            totalTodaysProfit = totalTodaysProfit.add(stock.getTodaysProfit());

            // Re-calculating previous close value manually to avoid missing getters in DTO
            BigDecimal units = BigDecimal.valueOf(stock.getUnits());
            BigDecimal ltp = stock.getLtp();
            BigDecimal todaysProfit = stock.getTodaysProfit() != null ? stock.getTodaysProfit() : BigDecimal.ZERO;
            BigDecimal currentTotalValue = ltp.multiply(units);
            BigDecimal previousTotalValue = currentTotalValue.subtract(todaysProfit);

            totalPreviousCloseValue = totalPreviousCloseValue.add(previousTotalValue);

            // Accumulate Total Investment for Overall P/L calculation
            totalInvestment = totalInvestment.add(stock.getInvestment());
        }

        totals.setTotalValue(totalValue);
        totals.setTodaysProfit(totalTodaysProfit);
        totals.setTotalInvestment(totalInvestment);

        // Calculate Today's Percent
        if (totalPreviousCloseValue.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal todaysPercent = totalTodaysProfit
                    .divide(totalPreviousCloseValue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            totals.setTodaysPercent(todaysPercent);
        }

        // --- NEW OVERALL P/L CALCULATION ---
        BigDecimal overallProfit = totalValue.subtract(totalInvestment);
        totals.setOverallProfit(overallProfit);

        if (totalInvestment.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal overallPercent = overallProfit
                    .divide(totalInvestment, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            totals.setOverallPercent(overallPercent);
        }

        return totals;
    }
}