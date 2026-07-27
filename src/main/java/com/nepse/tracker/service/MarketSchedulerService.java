package com.nepse.tracker.service;

import com.nepse.tracker.entity.NepseDailySummary;
import com.nepse.tracker.repository.NepseDailySummaryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Map;

/**
 * Persists a daily NEPSE market snapshot so historical trend analysis
 * doesn't depend on the (transient) live proxy data.
 */
@Slf4j
@Service
public class MarketSchedulerService {

    private final NepseDailySummaryRepository summaryRepo;
    private final MarketProxyClient marketProxyClient;

    public MarketSchedulerService(NepseDailySummaryRepository summaryRepo, MarketProxyClient marketProxyClient) {
        this.summaryRepo = summaryRepo;
        this.marketProxyClient = marketProxyClient;
    }

    // Runs automatically Sun-Thu at 3:15 PM Nepal Time
    @Scheduled(cron = "0 15 15 * * SUN-THU")
    public void fetchAndSaveDailyMarketSummary() {
        Map<String, Object> response = marketProxyClient.fetchSummary();

        if (response.isEmpty() || !response.containsKey("totalTurnover")) {
            log.info("Scheduled NEPSE summary task skipped (market closed or proxy offline).");
            return;
        }

        try {
            LocalDate today = LocalDate.now();

            double index = Double.parseDouble(response.get("nepseIndex").toString());
            double turnover = Double.parseDouble(response.get("totalTurnover").toString());
            double volume = Double.parseDouble(response.get("totalVolume").toString());

            if (summaryRepo.findBySummaryDate(today).isEmpty()) {
                summaryRepo.save(new NepseDailySummary(today, index, turnover, volume));
                log.info("Scheduled task: saved today's NEPSE summary (index={}).", index);
            }
        } catch (NumberFormatException e) {
            log.warn("Scheduled NEPSE summary task received malformed data: {}", e.getMessage());
        }
    }
}
