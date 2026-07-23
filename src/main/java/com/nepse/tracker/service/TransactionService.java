package com.nepse.tracker.service;

import com.nepse.tracker.entity.Portfolio;
import com.nepse.tracker.entity.Transaction;
import com.nepse.tracker.repository.PortfolioRepository;
import com.nepse.tracker.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private PortfolioRepository portfolioRepository;

    public Transaction addTransaction(Long portfolioId, String symbol, String type, int quantity, double price) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new RuntimeException("Portfolio not found"));

        Transaction transaction = new Transaction();
        transaction.setPortfolio(portfolio);
        transaction.setStockSymbol(symbol.toUpperCase());
        transaction.setType(type.toUpperCase()); // "BUY" or "SELL"
        transaction.setQuantity(quantity);
        transaction.setPrice(price);

        // Note: Using LocalDate.now() to match the entity definition
        transaction.setTransactionDate(java.time.LocalDate.now());

        return transactionRepository.save(transaction);
    }
}