package com.project.reimbursement.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class CurrencyService {

    private final RestTemplate restTemplate = new RestTemplate();

    // Converts amount from one currency to another
    // e.g. convert(500.0, "USD", "INR") → 41500.0
    public Double convert(Double amount, String fromCurrency, String toCurrency) {

        // No conversion needed if same currency
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return amount;
        }

        try {
            String url = "https://api.exchangerate-api.com/v4/latest/" + fromCurrency.toUpperCase();
            Map response = restTemplate.getForObject(url, Map.class);

            if (response == null || !response.containsKey("rates")) {
                throw new RuntimeException("Could not fetch exchange rates");
            }

            Map<String, Double> rates = (Map<String, Double>) response.get("rates");

            if (!rates.containsKey(toCurrency.toUpperCase())) {
                throw new RuntimeException("Currency not supported: " + toCurrency);
            }

            Double rate = rates.get(toCurrency.toUpperCase());

            // Round to 2 decimal places
            double converted = amount * rate;
            return Math.round(converted * 100.0) / 100.0;

        } catch (Exception e) {
            throw new RuntimeException("Currency conversion failed: " + e.getMessage());
        }
    }

    // Fetch all available currencies (used by frontend dropdown)
    public Map<String, Double> getAllRates(String baseCurrency) {
        try {
            String url = "https://api.exchangerate-api.com/v4/latest/" + baseCurrency.toUpperCase();
            Map response = restTemplate.getForObject(url, Map.class);
            return (Map<String, Double>) response.get("rates");
        } catch (Exception e) {
            throw new RuntimeException("Could not fetch rates: " + e.getMessage());
        }
    }
}
