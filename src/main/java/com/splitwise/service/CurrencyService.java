package com.splitwise.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Service for currency conversion using external APIs
 */
public class CurrencyService {
    
    private static final Logger logger = LoggerFactory.getLogger(CurrencyService.class);
    
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final Map<String, BigDecimal> exchangeRates;
    private long lastUpdateTime;
    private static final long CACHE_DURATION = 3600000; // 1 hour in milliseconds
    
    // API endpoints
    private static final String EXCHANGE_RATES_API = "https://api.exchangerate-api.com/v4/latest/USD";
    private static final String FIXER_API = "http://data.fixer.io/api/latest?access_key=YOUR_API_KEY&base=USD";
    
    public CurrencyService() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
        this.exchangeRates = new HashMap<>();
        this.lastUpdateTime = 0;
        
        // Initialize with some default rates
        initializeDefaultRates();
    }
    
    /**
     * Convert amount from one currency to another
     */
    public BigDecimal convertCurrency(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }
        
        try {
            updateExchangeRatesIfNeeded();
            
            // Convert to USD first if not already USD
            BigDecimal usdAmount = amount;
            if (!fromCurrency.equals("USD")) {
                BigDecimal fromRate = exchangeRates.get(fromCurrency);
                if (fromRate != null) {
                    usdAmount = amount.divide(fromRate, 4, RoundingMode.HALF_UP);
                } else {
                    logger.warn("Exchange rate not found for currency: {}", fromCurrency);
                    return amount; // Return original amount if rate not found
                }
            }
            
            // Convert from USD to target currency
            if (!toCurrency.equals("USD")) {
                BigDecimal toRate = exchangeRates.get(toCurrency);
                if (toRate != null) {
                    return usdAmount.multiply(toRate).setScale(2, RoundingMode.HALF_UP);
                } else {
                    logger.warn("Exchange rate not found for currency: {}", toCurrency);
                    return amount; // Return original amount if rate not found
                }
            }
            
            return usdAmount;
            
        } catch (Exception e) {
            logger.error("Error converting currency from {} to {}", fromCurrency, toCurrency, e);
            return amount; // Return original amount on error
        }
    }
    
    /**
     * Get exchange rate between two currencies
     */
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return BigDecimal.ONE;
        }
        
        try {
            updateExchangeRatesIfNeeded();
            
            BigDecimal fromRate = exchangeRates.get(fromCurrency);
            BigDecimal toRate = exchangeRates.get(toCurrency);
            
            if (fromRate != null && toRate != null) {
                return toRate.divide(fromRate, 4, RoundingMode.HALF_UP);
            }
            
        } catch (Exception e) {
            logger.error("Error getting exchange rate from {} to {}", fromCurrency, toCurrency, e);
        }
        
        return BigDecimal.ONE; // Return 1:1 rate on error
    }
    
    /**
     * Update exchange rates from API if cache is expired
     */
    private void updateExchangeRatesIfNeeded() throws IOException {
        long currentTime = System.currentTimeMillis();
        
        if (currentTime - lastUpdateTime > CACHE_DURATION) {
            logger.info("Updating exchange rates from API");
            fetchExchangeRates();
            lastUpdateTime = currentTime;
        }
    }
    
    /**
     * Fetch exchange rates from external API
     */
    private void fetchExchangeRates() throws IOException {
        try {
            // Try primary API first
            fetchFromExchangeRatesAPI();
        } catch (Exception e) {
            logger.warn("Failed to fetch from primary API, using fallback rates", e);
            // Could implement fallback to another API here
        }
    }
    
    /**
     * Fetch rates from exchangerate-api.com
     */
    private void fetchFromExchangeRatesAPI() throws IOException {
        Request request = new Request.Builder()
                .url(EXCHANGE_RATES_API)
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                String responseBody = response.body().string();
                JsonNode jsonNode = objectMapper.readTree(responseBody);
                
                JsonNode rates = jsonNode.get("rates");
                if (rates != null) {
                    exchangeRates.clear();
                    
                    // Add USD as base
                    exchangeRates.put("USD", BigDecimal.ONE);
                    
                    // Add other currencies
                    rates.fields().forEachRemaining(entry -> {
                        try {
                            BigDecimal rate = new BigDecimal(entry.getValue().asText());
                            exchangeRates.put(entry.getKey(), rate);
                        } catch (NumberFormatException e) {
                            logger.warn("Invalid rate for currency {}: {}", entry.getKey(), entry.getValue());
                        }
                    });
                    
                    logger.info("Successfully updated {} exchange rates", exchangeRates.size());
                }
            } else {
                throw new IOException("API request failed with code: " + response.code());
            }
        }
    }
    
    /**
     * Initialize with some default exchange rates (fallback)
     */
    private void initializeDefaultRates() {
        exchangeRates.put("USD", BigDecimal.ONE);
        exchangeRates.put("EUR", new BigDecimal("0.85"));
        exchangeRates.put("GBP", new BigDecimal("0.73"));
        exchangeRates.put("INR", new BigDecimal("82.50"));
        exchangeRates.put("JPY", new BigDecimal("110.00"));
        exchangeRates.put("CAD", new BigDecimal("1.25"));
        exchangeRates.put("AUD", new BigDecimal("1.35"));
        exchangeRates.put("CHF", new BigDecimal("0.92"));
        exchangeRates.put("CNY", new BigDecimal("6.45"));
        exchangeRates.put("SGD", new BigDecimal("1.35"));
        
        logger.info("Initialized with {} default exchange rates", exchangeRates.size());
    }
    
    /**
     * Get all available currencies
     */
    public Map<String, BigDecimal> getAvailableCurrencies() {
        updateExchangeRatesIfNeeded();
        return new HashMap<>(exchangeRates);
    }
    
    /**
     * Check if a currency is supported
     */
    public boolean isCurrencySupported(String currency) {
        return exchangeRates.containsKey(currency);
    }
}
