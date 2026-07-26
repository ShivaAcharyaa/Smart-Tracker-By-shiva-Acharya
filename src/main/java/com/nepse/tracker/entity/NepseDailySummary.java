package com.nepse.tracker.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "nepse_daily_summary")
public class NepseDailySummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private LocalDate summaryDate;

    private double nepseIndex;
    private double totalTurnover;
    private double totalVolume;

    public NepseDailySummary() {}

    public NepseDailySummary(LocalDate summaryDate, double nepseIndex, double totalTurnover, double totalVolume) {
        this.summaryDate = summaryDate;
        this.nepseIndex = nepseIndex;
        this.totalTurnover = totalTurnover;
        this.totalVolume = totalVolume;
    }

    public Long getId() { return id; }
    public LocalDate getSummaryDate() { return summaryDate; }
    public void setSummaryDate(LocalDate summaryDate) { this.summaryDate = summaryDate; }
    public double getNepseIndex() { return nepseIndex; }
    public void setNepseIndex(double nepseIndex) { this.nepseIndex = nepseIndex; }
    public double getTotalTurnover() { return totalTurnover; }
    public void setTotalTurnover(double totalTurnover) { this.totalTurnover = totalTurnover; }
    public double getTotalVolume() { return totalVolume; }
    public void setTotalVolume(double totalVolume) { this.totalVolume = totalVolume; }
}