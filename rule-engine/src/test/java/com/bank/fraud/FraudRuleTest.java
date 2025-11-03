package com.bank.fraud;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class FraudRuleTest {
    
    private FraudRule fraudRule;
    
    @BeforeEach
    public void setUp() {
        fraudRule = new FraudRule();
    }
    
    @Test
    public void testLowRiskTransaction() {
        Map<String, Object> transaction = new HashMap<>();
        transaction.put("amount", 100.0);
        transaction.put("country", "US");
        transaction.put("hour", 14);
        transaction.put("merchantNew", false);
        
        int score = fraudRule.calculateRiskScore(transaction);
        assertTrue(score < 40, "Low risk transaction should have score < 40");
        assertEquals("LOW", fraudRule.getRiskLevel(score));
    }
    
    @Test
    public void testHighRiskTransaction() {
        Map<String, Object> transaction = new HashMap<>();
        transaction.put("amount", 15000.0);
        transaction.put("country", "RU");
        transaction.put("hour", 3);
        transaction.put("merchantNew", true);
        
        int score = fraudRule.calculateRiskScore(transaction);
        assertTrue(score >= 70, "High risk transaction should have score >= 70");
        assertEquals("HIGH", fraudRule.getRiskLevel(score));
    }
    
    @Test
    public void testMediumRiskTransaction() {
        Map<String, Object> transaction = new HashMap<>();
        transaction.put("amount", 6000.0);
        transaction.put("country", "CA");
        transaction.put("hour", 10);
        transaction.put("merchantNew", false);
        
        int score = fraudRule.calculateRiskScore(transaction);
        assertTrue(score >= 40 && score < 70, "Medium risk should be 40-69");
        assertEquals("MEDIUM", fraudRule.getRiskLevel(score));
    }
    
    @Test
    public void testScoreCappedAt100() {
        Map<String, Object> transaction = new HashMap<>();
        transaction.put("amount", 999999.0);
        transaction.put("country", "XX");
        transaction.put("hour", 2);
        transaction.put("merchantNew", true);
        
        int score = fraudRule.calculateRiskScore(transaction);
        assertEquals(100, score, "Score should be capped at 100");
    }
}
