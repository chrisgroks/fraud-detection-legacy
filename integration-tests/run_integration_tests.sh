#!/bin/bash

echo "========================================="
echo "Running Integration Tests"
echo "========================================="

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m' # No Color

PASSED=0
FAILED=0

# Test 1: Rule Engine Health Check
echo -e "\n[TEST 1] Rule Engine Health Check"
if curl -f -s http://localhost:8080/health > /dev/null; then
    echo -e "${GREEN}✓ PASSED${NC}"
    PASSED=$((PASSED + 1))
else
    echo -e "${RED}✗ FAILED${NC}"
    FAILED=$((FAILED + 1))
fi

# Test 2: Model Service Health Check
echo -e "\n[TEST 2] Model Service Health Check"
if curl -f -s http://localhost:5000/health > /dev/null; then
    echo -e "${GREEN}✓ PASSED${NC}"
    PASSED=$((PASSED + 1))
else
    echo -e "${RED}✗ FAILED${NC}"
    FAILED=$((FAILED + 1))
fi

# Test 3: Transaction Check - Low Risk
echo -e "\n[TEST 3] Low Risk Transaction"
RESPONSE=$(curl -s -X POST http://localhost:8080/api/check-transaction \
    -H 'Content-Type: application/json' \
    -d '{"transactionId":"test-001","amount":100,"country":"US","hour":14,"merchantNew":false}')

if echo "$RESPONSE" | grep -q '"riskLevel":"LOW"'; then
    echo -e "${GREEN}✓ PASSED${NC}"
    echo "Response: $RESPONSE"
    PASSED=$((PASSED + 1))
else
    echo -e "${RED}✗ FAILED${NC}"
    echo "Response: $RESPONSE"
    FAILED=$((FAILED + 1))
fi

# Test 4: Transaction Check - High Risk
echo -e "\n[TEST 4] High Risk Transaction"
RESPONSE=$(curl -s -X POST http://localhost:8080/api/check-transaction \
    -H 'Content-Type: application/json' \
    -d '{"transactionId":"test-002","amount":15000,"country":"RU","hour":3,"merchantNew":true}')

if echo "$RESPONSE" | grep -q '"riskLevel":"HIGH"'; then
    echo -e "${GREEN}✓ PASSED${NC}"
    echo "Response: $RESPONSE"
    PASSED=$((PASSED + 1))
else
    echo -e "${RED}✗ FAILED${NC}"
    echo "Response: $RESPONSE"
    FAILED=$((FAILED + 1))
fi

# Test 5: Model Service Prediction
echo -e "\n[TEST 5] ML Model Prediction"
RESPONSE=$(curl -s -X POST http://localhost:5000/predict \
    -H 'Content-Type: application/json' \
    -d '{"amount":5000,"merchant":"Test Store"}')

if echo "$RESPONSE" | grep -q 'ml_risk_score'; then
    echo -e "${GREEN}✓ PASSED${NC}"
    echo "Response: $RESPONSE"
    PASSED=$((PASSED + 1))
else
    echo -e "${RED}✗ FAILED${NC}"
    echo "Response: $RESPONSE"
    FAILED=$((FAILED + 1))
fi

# Summary
echo -e "\n========================================="
echo "Integration Test Summary"
echo "========================================="
echo "Total Tests: $((PASSED + FAILED))"
echo -e "${GREEN}Passed: $PASSED${NC}"
echo -e "${RED}Failed: $FAILED${NC}"
echo "========================================="

if [ $FAILED -gt 0 ]; then
    exit 1
else
    exit 0
fi
