package com.nepse.tracker.controller;

import com.nepse.tracker.dto.StockSummaryDto;
import com.nepse.tracker.service.LiveMarketDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("/api/v1/market")
public class MarketApiController {

    @Autowired
    private LiveMarketDataService liveMarketDataService;

    // Your existing method for the All Stocks table
    @GetMapping("/stocks")
    public List<StockSummaryDto> getAllStocks() {
        return liveMarketDataService.fetchLiveStocks();
    }

    // The NEW method for the Dashboard Market Card
    @GetMapping("/summary")
    public String getMarketSummary() {
        try {
            // Java fetches the summary data from Python to bypass CORS blocks
            RestTemplate restTemplate = new RestTemplate();
            return restTemplate.getForObject("http://127.0.0.1:5000/summary", String.class);
        } catch (Exception e) {
            // Bulletproof fallback if the Python server is offline
            return "Server is offline";
        }
    }
}