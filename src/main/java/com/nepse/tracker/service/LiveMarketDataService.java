package com.nepse.tracker.service;

import com.nepse.tracker.dto.StockSummaryDto;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Applies day-over-day change calculations on top of the raw live snapshot
 * returned by the NEPSE market proxy.
 */
@Service
public class LiveMarketDataService {

    private final MarketProxyClient marketProxyClient;

    public LiveMarketDataService(MarketProxyClient marketProxyClient) {
        this.marketProxyClient = marketProxyClient;
    }

    public List<StockSummaryDto> fetchLiveStocks() {
        List<StockSummaryDto> stocks = marketProxyClient.fetchStocks();

        for (StockSummaryDto stock : stocks) {
            double ltp = stock.getLtp();
            double prevClose = stock.getPreviousClose();

            // STRICT CHECK: Only calculate if BOTH values are valid and greater than 0
            if (ltp > 0 && prevClose > 0) {
                double rawChange = ltp - prevClose;
                double rawPercent = (rawChange / prevClose) * 100.0;

                // Rounding strictly to 2 decimal places
                stock.setChange(Math.round(rawChange * 100.0) / 100.0);
                stock.setPercentChange(Math.round(rawPercent * 100.0) / 100.0);
            } else {
                // Fallback: If data is missing from NEPSE, don't invent math.
                stock.setChange(0.0);
                stock.setPercentChange(0.0);
            }
        }

        return stocks;
    }
}
