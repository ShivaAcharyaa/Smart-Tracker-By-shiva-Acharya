package com.nepse.tracker.controller;

import com.nepse.tracker.dto.StockSummaryDto;
import com.nepse.tracker.service.LiveMarketDataService;
import com.nepse.tracker.service.MarketProxyClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only REST endpoints backing the "All Stocks" table and the
 * dashboard's live market summary card.
 */
@RestController
@RequestMapping("/api/v1/market")
public class MarketApiController {

    private final LiveMarketDataService liveMarketDataService;
    private final MarketProxyClient marketProxyClient;

    public MarketApiController(LiveMarketDataService liveMarketDataService, MarketProxyClient marketProxyClient) {
        this.liveMarketDataService = liveMarketDataService;
        this.marketProxyClient = marketProxyClient;
    }

    @GetMapping("/stocks")
    public List<StockSummaryDto> getAllStocks() {
        return liveMarketDataService.fetchLiveStocks();
    }

    /** Passes the proxy's market summary straight through to the browser (bypasses CORS). */
    @GetMapping(value = "/summary", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getMarketSummary() {
        return marketProxyClient.fetchSummaryRaw();
    }
}
