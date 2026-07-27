package com.nepse.tracker.controller;

import com.nepse.tracker.dto.JournalDto;
import com.nepse.tracker.dto.PortfolioStockDto;
import com.nepse.tracker.dto.PortfolioTotalsDto;
import com.nepse.tracker.entity.Portfolio;
import com.nepse.tracker.entity.Transaction;
import com.nepse.tracker.repository.PortfolioRepository;
import com.nepse.tracker.repository.TransactionRepository;
import com.nepse.tracker.service.JournalService;
import com.nepse.tracker.service.LiveMarketDataService;
import com.nepse.tracker.service.PortfolioService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Controller
@RequestMapping("/portfolio")
public class PortfolioController {

    @Autowired private PortfolioRepository portfolioRepo;
    @Autowired private TransactionRepository transactionRepo;
    @Autowired private PortfolioService portfolioService;
    @Autowired private LiveMarketDataService marketDataService;
    @Autowired private JournalService journalService;

    @GetMapping
    public String viewPortfolio(@RequestParam(required = false) Long id, Model model, @AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) return "redirect:/";

        String email = principal.getAttribute("email");
        List<Portfolio> portfolios = portfolioService.getUserPortfolios(email);

        model.addAttribute("portfolios", portfolios);
        model.addAttribute("marketStocks", marketDataService.fetchLiveStocks());
        model.addAttribute("userName", principal.getAttribute("name"));
        model.addAttribute("userEmail", email);
        model.addAttribute("userAvatar", principal.getAttribute("picture"));

        if (id == null) {
            model.addAttribute("activePortfolio", null);
            return "portfolio";
        }

        Portfolio activePortfolio = portfolioRepo.findById(id).orElse(null);
        if (activePortfolio != null) {
            model.addAttribute("activePortfolio", activePortfolio);

            List<PortfolioStockDto> portfolioData = portfolioService.getPortfolioAnalysis(activePortfolio.getId());
            model.addAttribute("portfolioData", portfolioData);

            PortfolioTotalsDto totals = portfolioService.getPortfolioTotals(portfolioData);
            model.addAttribute("portfolioTotals", totals);

            // ADD THIS INSTEAD
            JournalDto journalData = journalService.getJournalSummary(activePortfolio.getId());
            model.addAttribute("journalData", journalData);
        }
        return "portfolio";
    }

    // FIXED: Changed from "/portfolio/add" to "/add" to prevent duplicate paths
    @PostMapping("/add")
    public String addPortfolio(@RequestParam String name, RedirectAttributes redirectAttributes, @AuthenticationPrincipal OAuth2User principal) {
        try {
            // Dynamically get the logged-in user's email
            String userEmail = principal.getAttribute("email");

            // Attempt to create the portfolio (throws error if duplicate)
            portfolioService.createPortfolio(name, userEmail);

            // Success! Send a success message.
            redirectAttributes.addFlashAttribute("successMessage", "Portfolio created successfully.");
        } catch (IllegalArgumentException e) {
            // Validation Failed! Send the error message back to the dashboard.
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/dashboard";
    }

    @PostMapping("/transaction/add")
    public String addTransaction(
            @RequestParam Long portfolioId,
            @RequestParam String type,
            @RequestParam String stockSymbol,
            @RequestParam int quantity,
            @RequestParam double price,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate transactionDate,
            @RequestParam(required = false, defaultValue = "Unspecified") String tradeRationale) {

        Portfolio p = portfolioRepo.findById(portfolioId).orElseThrow();
        Transaction t = new Transaction();
        t.setPortfolio(p);
        t.setType(type.toUpperCase());
        t.setStockSymbol(stockSymbol.toUpperCase());
        t.setQuantity(quantity);
        t.setPrice(price);
        t.setTransactionDate(transactionDate);
        t.setTradeRationale(tradeRationale);

        transactionRepo.save(t);
        return "redirect:/portfolio?id=" + portfolioId;
    }

    @PostMapping("/delete")
    public String deletePortfolio(@RequestParam Long id, @AuthenticationPrincipal OAuth2User principal) {
        if (principal != null) {
            portfolioRepo.deleteById(id);
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/transaction/delete")
    public String deleteTransaction(@RequestParam Long transactionId, @RequestParam Long portfolioId) {
        transactionRepo.deleteById(transactionId);
        return "redirect:/portfolio?id=" + portfolioId;
    }

    @PostMapping("/rename")
    public String renamePortfolio(@RequestParam Long id, @RequestParam String newName, @AuthenticationPrincipal OAuth2User principal) {
        if (principal != null) {
            Portfolio p = portfolioRepo.findById(id).orElse(null);
            if (p != null) {
                p.setName(newName);
                portfolioRepo.save(p);
            }
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/transaction/import")
    public String importMeroshareCsv(@RequestParam("file") MultipartFile file, @RequestParam Long portfolioId) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;
            Portfolio p = portfolioRepo.findById(portfolioId).orElseThrow();

            while ((line = br.readLine()) != null) {
                if (isFirstLine) { isFirstLine = false; continue; }

                String[] data = line.split(",");
                if (data.length >= 5) {
                    Transaction t = new Transaction();
                    t.setPortfolio(p);
                    t.setStockSymbol(data[1].replace("\"", "").trim().toUpperCase());

                    try {
                        t.setTransactionDate(java.time.LocalDate.parse(data[2].replace("\"", "").trim()));
                    } catch (Exception e) {
                        t.setTransactionDate(java.time.LocalDate.now());
                    }

                    t.setQuantity((int) Double.parseDouble(data[3].replace("\"", "").trim()));
                    t.setPrice(Double.parseDouble(data[4].replace("\"", "").trim()));
                    t.setType("BUY");

                    // Prevent null crashes on CSV imports
                    t.setTradeRationale("Imported from MeroShare CSV");

                    transactionRepo.save(t);
                }
            }
        } catch (Exception e) {
            log.warn("CSV import failed: {}", e.getMessage());
        }
        return "redirect:/portfolio?id=" + portfolioId;
    }

    @PostMapping("/transaction/import/review")
    public String reviewCsvImport(@RequestParam("file") MultipartFile file, @RequestParam Long portfolioId, Model model) {
        List<Transaction> pendingTransactions = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                if (isFirstLine) { isFirstLine = false; continue; }

                String[] data = line.split(",");
                if (data.length >= 3) {
                    Transaction t = new Transaction();
                    t.setStockSymbol(data[1].replace("\"", "").trim().toUpperCase());

                    try {
                        t.setQuantity((int) Double.parseDouble(data[2].replace("\"", "").trim()));
                    } catch (Exception e) {
                        t.setQuantity(0);
                    }

                    t.setPrice(0.0);
                    t.setType("BUY");
                    t.setTransactionDate(java.time.LocalDate.now());

                    if (t.getQuantity() > 0) {
                        pendingTransactions.add(t);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("CSV parse error: {}", e.getMessage());
        }

        Portfolio p = portfolioRepo.findById(portfolioId).orElseThrow();
        model.addAttribute("portfolio", p);
        model.addAttribute("pendingTransactions", pendingTransactions);

        return "review-import";
    }

    @PostMapping("/stock/edit")
    public String editStockInPortfolio(@RequestParam Long portfolioId, @RequestParam String symbol,
                                       @RequestParam int units, @RequestParam double wacc) {

        transactionRepo.forceDeleteStock(portfolioId, symbol);

        Portfolio p = portfolioRepo.findById(portfolioId).orElseThrow();
        Transaction newTx = new Transaction();
        newTx.setPortfolio(p);
        newTx.setStockSymbol(symbol.toUpperCase());
        newTx.setType("BUY");
        newTx.setQuantity(units);
        newTx.setPrice(wacc);
        newTx.setTransactionDate(java.time.LocalDate.now());

        transactionRepo.save(newTx);

        return "redirect:/portfolio?id=" + portfolioId;
    }

    @PostMapping("/transaction/import/confirm")
    public String confirmCsvImport(
            @RequestParam Long portfolioId,
            @RequestParam("symbols") List<String> symbols,
            @RequestParam("quantities") List<Integer> quantities,
            @RequestParam("prices") List<Double> prices,
            @RequestParam("dates") List<String> dates,
            @RequestParam("types") List<String> types,
            @RequestParam("rationales") List<String> rationales) { // Grab the journals

        Portfolio p = portfolioRepo.findById(portfolioId).orElseThrow();

        for (int i = 0; i < symbols.size(); i++) {
            Transaction t = new Transaction();
            t.setPortfolio(p);
            t.setStockSymbol(symbols.get(i).toUpperCase());

            // Set dynamic fields from the form
            t.setType(types.get(i).toUpperCase());
            t.setTradeRationale(rationales.get(i));

            t.setQuantity(quantities.get(i));
            t.setPrice(prices.get(i));

            try {
                t.setTransactionDate(java.time.LocalDate.parse(dates.get(i)));
            } catch (Exception e) {
                t.setTransactionDate(java.time.LocalDate.now());
            }

            transactionRepo.save(t);
        }

        return "redirect:/portfolio?id=" + portfolioId;
    }

    @PostMapping("/stock/delete")
    public String deleteStockFromPortfolio(@RequestParam Long portfolioId, @RequestParam String symbol) {
        transactionRepo.forceDeleteStock(portfolioId, symbol);
        return "redirect:/portfolio?id=" + portfolioId;
    }
}