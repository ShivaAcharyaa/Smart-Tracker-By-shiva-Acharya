package com.nepse.tracker.service;

import com.nepse.tracker.entity.NepseDailySummary;
import com.nepse.tracker.repository.NepseDailySummaryRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.Map;

@Service
public class MarketSchedulerService {

    private final NepseDailySummaryRepository summaryRepo;

    public MarketSchedulerService(NepseDailySummaryRepository summaryRepo) {
        this.summaryRepo = summaryRepo;
    }

    // Runs automatically Sun-Thu at 3:15 PM Nepal Time
    @Scheduled(cron = "0 15 15 * * SUN-THU")
    public void fetchAndSaveDailyMarketSummary() {
        try {
            RestTemplate restTemplate = new RestTemplate();
            Map<String, Object> response = restTemplate.getForObject("http://127.0.0.1:5000/summary", Map.class);

            if (response != null && response.containsKey("totalTurnover")) {
                LocalDate today = LocalDate.now();

                double index = Double.parseDouble(response.get("nepseIndex").toString());
                double turnover = Double.parseDouble(response.get("totalTurnover").toString());
                double volume = Double.parseDouble(response.get("totalVolume").toString());

                if (summaryRepo.findBySummaryDate(today).isEmpty()) {
                    summaryRepo.save(new NepseDailySummary(today, index, turnover, volume));
                    System.out.println("✅ Scheduled Task: Saved today's NEPSE summary.");
                }
            }
        } catch (Exception e) {
            System.err.println("Notice: Scheduled task skipped (Market closed or server offline).");
        }
    }
}