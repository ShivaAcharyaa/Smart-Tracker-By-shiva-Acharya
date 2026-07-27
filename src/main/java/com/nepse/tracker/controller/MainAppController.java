package com.nepse.tracker.controller;

import com.nepse.tracker.dto.StockSummaryDto;
import com.nepse.tracker.entity.Portfolio;
import com.nepse.tracker.entity.Transaction;
import com.nepse.tracker.repository.TransactionRepository;
import com.nepse.tracker.service.MarketProxyClient;
import com.nepse.tracker.service.PortfolioService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Controller
public class MainAppController {

    private final PortfolioService portfolioService;
    private final TransactionRepository transactionRepo;
    private final MarketProxyClient marketProxyClient;

    public MainAppController(PortfolioService portfolioService,
                             TransactionRepository transactionRepo,
                             MarketProxyClient marketProxyClient) {
        this.portfolioService = portfolioService;
        this.transactionRepo = transactionRepo;
        this.marketProxyClient = marketProxyClient;
    }

    // ==========================================
    // GLOBAL MODEL DATA (Runs before every page)
    // ==========================================
    @ModelAttribute
    public void populateUserModel(Model model, @AuthenticationPrincipal OAuth2User principal) {
        if (principal != null) {
            model.addAttribute("userName", principal.getAttribute("name"));
            model.addAttribute("userEmail", principal.getAttribute("email"));
            model.addAttribute("userAvatar", principal.getAttribute("picture"));
        }
    }

    // ==========================================
    // PUBLIC ROUTES
    // ==========================================
    @GetMapping("/")
    public String index() {
        return "index";
    }

    // ==========================================
    // PROTECTED ROUTES (Requires Google Login)
    // ==========================================

    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) return "redirect:/"; // Kick out unauthenticated users

        String email = principal.getAttribute("email");
        List<Portfolio> portfolios = portfolioService.getUserPortfolios(email);


        model.addAttribute("portfolios", portfolios);
        return "dashboard";
    }

    @GetMapping("/stocks")
    public String allStocks(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) return "redirect:/";
        return "all-stocks";
    }

    @GetMapping("/calculator")
    public String calculator(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) return "redirect:/";
        return "calculator";
    }

    @GetMapping("/settings")
    public String settings(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) return "redirect:/";
        return "settings";
    }

    // ==========================================
    // CSV EXPORT LOGIC
    // ==========================================
    @GetMapping("/settings/export")
    public void exportPortfolioCsv(HttpServletResponse response, @AuthenticationPrincipal OAuth2User principal) throws Exception {
        if (principal == null) return; // Prevent unauthorized downloads

        // Tell the browser this is a file download
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"My_SmartTrack_Portfolio.csv\"");

        PrintWriter writer = response.getWriter();

        // The Exact Requested CSV Column Headers
        writer.println("Portfolio Name,Stock Symbol,Transaction Type,Quantity,Price (WACC),Date,INVESTMENT,RECEIVABLE AMOUNT,UNREALIZED P/L,P/L %");

        // 1. Fetch all transactions from MySQL
        List<Transaction> transactions = transactionRepo.findAll();

        // 2. Fetch Live Prices directly from your Python API
        Map<String, Double> livePrices = new HashMap<>();
        List<StockSummaryDto> stocks = marketProxyClient.fetchStocks();
        if (stocks.isEmpty()) {
            log.warn("Market proxy offline during CSV export; falling back to WACC for unrealized P/L.");
        } else {
            for (StockSummaryDto stock : stocks) {
                if (stock.getSymbol() != null) {
                    livePrices.put(stock.getSymbol().toUpperCase(), stock.getLtp());
                }
            }
        }

        // 3. Process the math and write row by row
        for (Transaction t : transactions) {
            String portfolioName = (t.getPortfolio() != null) ? t.getPortfolio().getName() : "Unknown";
            String symbol = (t.getStockSymbol() != null) ? t.getStockSymbol().toUpperCase() : "";
            String dateStr = (t.getTransactionDate() != null) ? t.getTransactionDate().toString() : "";

            int quantity = t.getQuantity();
            double wacc = t.getPrice();

            // Core Calculations
            double investment = quantity * wacc;
            double ltp = livePrices.getOrDefault(symbol, wacc);
            double receivable = quantity * ltp;
            double unrealized = receivable - investment; // Positive = Profit, Negative = Loss
            double percent = (investment > 0) ? (unrealized / investment) * 100 : 0.0;

            // Format and print the row matching the 10 headers perfectly
            writer.printf("\"%s\",\"%s\",\"%s\",%d,%.2f,\"%s\",%.2f,%.2f,%.2f,%.2f%%\n",
                    portfolioName,
                    symbol,
                    t.getType(),
                    quantity,
                    wacc,
                    dateStr,
                    investment,
                    receivable,
                    unrealized,
                    percent
            );
        }

        writer.flush();
        writer.close();
    }
}