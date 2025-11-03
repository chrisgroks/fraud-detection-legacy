#!/bin/bash

# Quick verification script for fraud detection demo
# Run this before presenting to ensure everything works

set -e  # Exit on error

echo "========================================="
echo "Fraud Detection Demo - Quick Verification"
echo "========================================="
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

PASSED=0
FAILED=0

# Test 1: Java Build
echo -e "\n${YELLOW}[1/5] Testing Java Rule Engine Build...${NC}"
cd rule-engine
if mvn clean compile -q -DskipTests > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Java build successful${NC}"
    PASSED=$((PASSED + 1))
else
    echo -e "${RED}✗ Java build failed${NC}"
    FAILED=$((FAILED + 1))
fi
cd ..

# Test 2: Java Tests
echo -e "\n${YELLOW}[2/5] Running Java Tests...${NC}"
cd rule-engine
if mvn test -q > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Java tests passed (4/4)${NC}"
    PASSED=$((PASSED + 1))
else
    echo -e "${RED}✗ Java tests failed${NC}"
    FAILED=$((FAILED + 1))
fi
cd ..

# Test 3: Python Setup
echo -e "\n${YELLOW}[3/5] Testing Python Model Service...${NC}"
cd model-service
if [ ! -d "venv" ]; then
    echo "Creating virtual environment..."
    python3 -m venv venv > /dev/null 2>&1
    ./venv/bin/pip install -q -r requirements.txt > /dev/null 2>&1
fi

if ./venv/bin/pytest test_model.py -q > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Python tests passed (3/3)${NC}"
    PASSED=$((PASSED + 1))
else
    echo -e "${RED}✗ Python tests failed${NC}"
    FAILED=$((FAILED + 1))
fi
cd ..

# Test 4: Docker Availability
echo -e "\n${YELLOW}[4/5] Checking Docker...${NC}"
if docker --version > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Docker is available${NC}"
    PASSED=$((PASSED + 1))
else
    echo -e "${RED}✗ Docker not found${NC}"
    FAILED=$((FAILED + 1))
fi

# Test 5: Jenkins Config
echo -e "\n${YELLOW}[5/5] Validating Jenkins Config...${NC}"
cd jenkins-demo
if docker-compose config > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Jenkins docker-compose config valid${NC}"
    PASSED=$((PASSED + 1))
else
    echo -e "${RED}✗ Jenkins config invalid${NC}"
    FAILED=$((FAILED + 1))
fi
cd ..

# Summary
echo ""
echo "========================================="
echo "Verification Summary"
echo "========================================="
echo -e "${GREEN}Passed: $PASSED/5${NC}"
if [ $FAILED -gt 0 ]; then
    echo -e "${RED}Failed: $FAILED/5${NC}"
    echo ""
    echo "❌ Some checks failed. Please fix before demo."
    exit 1
else
    echo -e "${GREEN}Failed: 0/5${NC}"
    echo ""
    echo "✅ All checks passed! Demo is ready."
    echo ""
    echo "Quick start commands:"
    echo "  Jenkins:   cd jenkins-demo && docker-compose up -d"
    echo "  Java:      cd rule-engine && mvn spring-boot:run"
    echo "  Python:    cd model-service && ./venv/bin/python app.py"
    echo ""
    echo "Access Jenkins at: http://localhost:8080/jenkins/"
    exit 0
fi
