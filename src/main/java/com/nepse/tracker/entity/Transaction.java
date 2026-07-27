package com.nepse.tracker.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@Entity
public class Transaction {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id", nullable = false)
    @JsonIgnore
    private Portfolio portfolio;

    private String type; // BUY or SELL
    private String stockSymbol;
    private LocalDate transactionDate;
    private int quantity;
    private double price;

    @Column(length = 500)
    private String tradeRationale = "Unspecified";

    public Transaction() {}


}