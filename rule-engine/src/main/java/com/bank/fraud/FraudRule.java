package com.bank.fraud;

import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class FraudRule {
    
    /**
     * Calculate risk score for a transaction
     * Simple rule-based approach (not real ML)
     */
    public int calculateRiskScore(Map<String, Object> transaction) {
        int riskScore = 0;
        
        // Rule 1: High amount transactions
        if (transaction.containsKey("amount")) {
            double amount = ((Number) transaction.get("amount")).doubleValue();
            if (amount > 10000) {
                riskScore += 40;
            } else if (amount > 5000) {
                riskScore += 20;
            } else if (amount > 1000) {
                riskScore += 10;
            }
        }
        
        // Rule 2: Foreign country
        if (transaction.containsKey("country")) {
            String country = (String) transaction.get("country");
            if (!"US".equals(country) && !"UK".equals(country)) {
                riskScore += 30;
            }
        }
        
        // Rule 3: Late night transaction
        if (transaction.containsKey("hour")) {
            int hour = ((Number) transaction.get("hour")).intValue();
            if (hour >= 0 && hour < 6) {
                riskScore += 20;
            }
        }
        
        // Rule 4: New merchant
        if (transaction.containsKey("merchantNew")) {
            boolean isNew = (Boolean) transaction.get("merchantNew");
            if (isNew) {
                riskScore += 15;
            }
        }
        
        // Cap at 100
        return Math.min(riskScore, 100);
    }
    
    public String getRiskLevel(int score) {
        if (score >= 70) return "HIGH";
        if (score >= 40) return "MEDIUM";
        return "LOW";
    }
}
