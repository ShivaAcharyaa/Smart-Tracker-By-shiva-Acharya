package com.nepse.tracker.controller;

import com.nepse.tracker.service.PortfolioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AppController {
    @org.springframework.beans.factory.annotation.Autowired
    private com.nepse.tracker.repository.TransactionRepository transactionRepo;
    private void addUserDetailsToModel(Model model, OAuth2User principal) {
        if (principal != null) {
            model.addAttribute("userName", principal.getAttribute("name"));
            model.addAttribute("userEmail", principal.getAttribute("email"));
            model.addAttribute("userAvatar", principal.getAttribute("picture"));
        }
    }



    @GetMapping("/stocks")
    public String allStocks(Model model, @AuthenticationPrincipal OAuth2User principal) {
        addUserDetailsToModel(model, principal);
        return "all-stocks"; // This must match the name of all-stocks.html exactly
    }
    @Autowired
    private PortfolioService portfolioService;


    @GetMapping("/calculator")
    public String calculator(Model model, @AuthenticationPrincipal OAuth2User principal) {
        addUserDetailsToModel(model, principal);
        return "calculator";
    }

    @GetMapping("/settings")
    public String settings(Model model, @AuthenticationPrincipal OAuth2User principal) {
        addUserDetailsToModel(model, principal);
        return "settings";
    }
    // Handles the CSV Export Download with exactly the requested columns
    @org.springframework.web.bind.annotation.GetMapping("/settings/export")
    public void exportPortfolioCsv(jakarta.servlet.http.HttpServletResponse response) throws Exception {
        // Tell the browser this is a file download
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"My_SmartTrack_Portfolio.csv\"");

        java.io.PrintWriter writer = response.getWriter();

        // The Exact Requested CSV Column Headers
        writer.println("Portfolio Name,Stock Symbol,Transaction Type,Quantity,Price (WACC),Date,INVESTMENT,RECEIVABLE AMOUNT,UNREALIZED P/L,P/L %");

        // 1. Fetch all transactions from MySQL
        java.util.List<com.nepse.tracker.entity.Transaction> transactions = transactionRepo.findAll();

        // 2. Fetch Live Prices directly from your Python API to calculate current values
        java.util.Map<String, Double> livePrices = new java.util.HashMap<>();
        try {
            org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
            java.util.List<java.util.Map<String, Object>> stocks = restTemplate.getForObject("http://localhost:5000/", java.util.List.class);

            if (stocks != null) {
                for (java.util.Map<String, Object> stock : stocks) {
                    String sym = (String) stock.get("symbol");
                    Object ltpObj = stock.get("ltp");
                    double ltp = 0.0;
                    if (ltpObj instanceof Number) {
                        ltp = ((Number) ltpObj).doubleValue();
                    }
                    if (sym != null) {
                        livePrices.put(sym.toUpperCase(), ltp);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Warning: Python API offline during CSV Export. Using WACC as fallback.");
        }

        // 3. Process the math and write row by row
        for (com.nepse.tracker.entity.Transaction t : transactions) {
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