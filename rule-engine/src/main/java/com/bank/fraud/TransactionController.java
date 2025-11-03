package com.bank.fraud;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TransactionController {
    
    @Autowired
    private FraudRule fraudRule;
    
    @PostMapping("/check-transaction")
    public ResponseEntity<Map<String, Object>> checkTransaction(@RequestBody Map<String, Object> transaction) {
        int riskScore = fraudRule.calculateRiskScore(transaction);
        String riskLevel = fraudRule.getRiskLevel(riskScore);
        
        Map<String, Object> response = new HashMap<>();
        response.put("riskScore", riskScore);
        response.put("riskLevel", riskLevel);
        response.put("transactionId", transaction.get("transactionId"));
        response.put("approved", riskScore < 70);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "fraud-rule-engine");
        return ResponseEntity.ok(status);
    }
}
