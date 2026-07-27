package com.nepse.tracker.service;

import com.nepse.tracker.dto.StockSummaryDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Single point of contact for the Flask/Python NEPSE market-data proxy.
 * <p>
 * Previously every consumer (dashboard controller, scheduler, REST API,
 * CSV export) built its own {@link RestTemplate} and hardcoded the proxy's
 * {@code 127.0.0.1:5000} address. That made the base URL impossible to
 * change per-environment and meant four near-identical try/catch blocks.
 * This class centralizes the base URL (configurable via
 * {@code market.proxy.base-url}) and exposes typed, failure-safe accessors
 * that never throw - callers get an empty/absent result if the proxy is
 * offline, instead of having to duplicate error handling.
 */
@Slf4j
@Service
public class MarketProxyClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public MarketProxyClient(RestTemplate restTemplate,
                             @Value("${market.proxy.base-url:http://127.0.0.1:5000}") String baseUrl) {
        this.restTemplate = restTemplate;
        // Tolerate a trailing slash in configuration so we don't produce "//summary".
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    /**
     * Live per-stock snapshot for every listed symbol (dashboard, all-stocks
     * table, CSV export). Returns an empty list if the proxy is unreachable.
     */
    public List<StockSummaryDto> fetchStocks() {
        try {
            StockSummaryDto[] response = restTemplate.getForObject(baseUrl + "/", StockSummaryDto[].class);
            return response != null ? Arrays.asList(response) : Collections.emptyList();
        } catch (RestClientException e) {
            log.warn("NEPSE market proxy unreachable while fetching live stocks: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Market-wide summary (NEPSE index, turnover, volume) as a parsed map.
     * Returns an empty map if the proxy is unreachable.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> fetchSummary() {
        try {
            Map<String, Object> response = restTemplate.getForObject(baseUrl + "/summary", Map.class);
            return response != null ? response : Collections.emptyMap();
        } catch (RestClientException e) {
            log.debug("NEPSE market proxy unreachable while fetching summary: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    /**
     * Market-wide summary as a raw JSON string, for endpoints that simply
     * pass the proxy's response straight through to the browser.
     */
    public String fetchSummaryRaw() {
        try {
            return restTemplate.getForObject(baseUrl + "/summary", String.class);
        } catch (RestClientException e) {
            log.debug("NEPSE market proxy unreachable while fetching raw summary: {}", e.getMessage());
            return "{\"status\":\"offline\"}";
        }
    }
}
