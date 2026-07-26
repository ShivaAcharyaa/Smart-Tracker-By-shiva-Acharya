package com.nepse.tracker.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
@Data
@Entity
public class Portfolio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String color;
    private String userEmail;

    // EAGER loading ensures the database connection doesn't close too early
    @OneToMany(mappedBy = "portfolio", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Transaction> transactions = new ArrayList<>();

    public Portfolio() {}

    public Portfolio(String name, String color, String userEmail) {
        this.name = name;
        this.color = color;
        this.userEmail = userEmail;
    }

    // Safe helper method for Thymeleaf
    public int getStockCount() {
        return (transactions == null) ? 0 : transactions.size();
    }


}