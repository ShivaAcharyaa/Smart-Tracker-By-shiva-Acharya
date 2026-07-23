package com.nepse.tracker.service;

import com.nepse.tracker.dto.StockSummaryDto;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

@Service
public class LiveMarketDataService {

    public List<StockSummaryDto> fetchLiveStocks() {
        try {
            RestTemplate restTemplate = new RestTemplate();
            StockSummaryDto[] response = restTemplate.getForObject("http://127.0.0.1:5000/", StockSummaryDto[].class);

            if (response != null) {
                List<StockSummaryDto> stocks = Arrays.asList(response);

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
        } catch (Exception e) {
            System.err.println("Error fetching from Python API: " + e.getMessage());
        }
        return new ArrayList<>();
    }
}