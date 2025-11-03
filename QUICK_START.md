# Quick Start Guide - Fraud Detection Demo

Get the demo running in under 5 minutes.

---

## 🚀 Fastest Path to Demo

### Step 1: Verify Prerequisites
```bash
docker --version
docker-compose --version
```

### Step 2: Test the Services

**Terminal 1 - Rule Engine:**
```bash
cd rule-engine
mvn clean test
mvn spring-boot:run
```

**Terminal 2 - Model Service:**
```bash
cd model-service
pip install -r requirements.txt
pytest test_model.py -v
python app.py
```

**Terminal 3 - Test the APIs:**
```bash
# Wait 30 seconds for services to start

# Rule Engine health
curl http://localhost:8080/health

# Model Service health
curl http://localhost:5000/health

# Test transaction (low risk)
curl -X POST http://localhost:8080/api/check-transaction \
  -H 'Content-Type: application/json' \
  -d '{
    "transactionId": "demo-001",
    "amount": 100,
    "country": "US",
    "hour": 14,
    "merchantNew": false
  }'

# Test transaction (high risk)
curl -X POST http://localhost:8080/api/check-transaction \
  -H 'Content-Type: application/json' \
  -d '{
    "transactionId": "demo-002",
    "amount": 15000,
    "country": "RU",
    "hour": 3,
    "merchantNew": true
  }'
```

---

## 🎬 Demo Script (3 minutes)

### Introduction (30 seconds)
> "This is our legacy fraud detection system. It has a 448-line Jenkins pipeline with 17 stages, 3 custom shared libraries, manual approval gates, and Docker-in-Docker complexity. Traditional migration tools take 5-7 days. Let's watch Devin do it in 3 minutes."

### Show the Jenkinsfile (30 seconds)
```bash
# Open in editor
code Jenkinsfile

# Highlight the complexity:
# - Line 1: @Library('fraud-detection-lib@v1.0') _
# - Lines 102-223: Parallel stages
# - Lines 287-299: Manual approval gate
# - Lines 337-357: Complex conditionals
# - Throughout: if (isUnix()) checks everywhere
```

### Show Shared Libraries (30 seconds)
```bash
ls -l vars/
cat vars/deployModel.groovy | head -20
cat vars/runComplianceCheck.groovy | head -30
```

> "Three custom shared libraries with hard-coded paths, platform-specific logic, and no error handling. This is what makes manual migration take days."

### Run Devin Migration (1 minute)
> [Demo Devin analyzing and migrating the pipeline]
> 
> "Watch it:
> - Parse the 448-line Jenkinsfile
> - Identify the 3 shared libraries
> - Convert manual approval gates to GitHub environments
> - Translate Docker-in-Docker to service containers
> - Remove platform-specific logic
> - Generate a clean GitHub Actions workflow
> - Complete, tested, ready to commit"

### Show Results (30 seconds)
```bash
# Show the generated workflow
cat .github/workflows/main.yml

# Highlight improvements:
# - ~200 lines vs 448
# - No platform-specific logic
# - Native GitHub secrets
# - Environment protection rules
# - Cleaner, more maintainable
```

### Closing (30 seconds)
> "Done. What would take 5-7 days of manual work - analyzing, translating, testing, debugging - Devin did in 3 minutes. Complete, correct, ready to use. That's the difference."

---

## 🧪 Running Integration Tests

```bash
cd integration-tests

# Start all services (Kafka, Redis, Rule Engine, Model Service)
docker-compose -f docker-compose.test.yml up -d

# Wait for services to be ready
echo "Waiting 45 seconds for services to start..."
sleep 45

# Run integration tests
./run_integration_tests.sh

# View logs if needed
docker-compose -f docker-compose.test.yml logs

# Cleanup
docker-compose -f docker-compose.test.yml down -v
```

Expected output:
```
[TEST 1] Rule Engine Health Check
✓ PASSED

[TEST 2] Model Service Health Check
✓ PASSED

[TEST 3] Low Risk Transaction
✓ PASSED

[TEST 4] High Risk Transaction
✓ PASSED

[TEST 5] ML Model Prediction
✓ PASSED

=========================================
Integration Test Summary
=========================================
Total Tests: 5
Passed: 5
Failed: 0
=========================================
```

---

## 🐛 Troubleshooting

### Services won't start
```bash
# Check if ports are in use
lsof -i :8080  # Rule Engine
lsof -i :5000  # Model Service

# Kill processes if needed
kill -9 <PID>
```

### Maven build fails
```bash
# Clean Maven cache
rm -rf ~/.m2/repository
cd rule-engine
mvn clean install -U
```

### Python tests fail
```bash
# Recreate virtual environment
cd model-service
rm -rf venv
python -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate
pip install -r requirements.txt
pytest test_model.py -v
```

### Docker Compose fails
```bash
# Clean up all containers
docker-compose -f docker-compose.test.yml down -v
docker system prune -f

# Rebuild images
docker-compose -f docker-compose.test.yml build --no-cache
docker-compose -f docker-compose.test.yml up -d
```

### Integration tests timeout
```bash
# Increase wait time
sleep 60  # Instead of 45

# Check service health manually
curl http://localhost:8080/health
curl http://localhost:5000/health
docker-compose -f docker-compose.test.yml ps
```

---

## 📋 Pre-Demo Checklist

- [ ] Docker running
- [ ] Java 11+ installed (`java -version`)
- [ ] Maven installed (`mvn -version`)
- [ ] Python 3.9+ installed (`python --version`)
- [ ] All dependencies downloaded (run `mvn compile` and `pip install -r requirements.txt`)
- [ ] Ports 8080, 5000 available
- [ ] Jenkinsfile open in editor
- [ ] Terminal windows ready
- [ ] Demo script practiced

---

## 🎯 Key Points to Emphasize

1. **Complexity is real** - 448 lines, shared libraries, approval gates
2. **Pain points are genuine** - Platform logic, scattered credentials, hard-coded paths
3. **Traditional migration is slow** - 5-7 days of manual work
4. **Devin is fast** - 3 minutes, automated, complete
5. **Result is production-ready** - Clean, tested, maintainable

---

## 📸 Screenshots to Prepare

1. Jenkinsfile with line count
2. vars/ directory showing shared libraries
3. Complex parallel stages
4. Manual approval gate section
5. Platform-specific if/else blocks
6. Integration test output (all passing)
7. Generated GitHub Actions workflow (clean and simple)

---

## ⏱️ Timing Breakdown

| Section | Time | Notes |
|---------|------|-------|
| Introduction | 0:30 | Set context |
| Show complexity | 1:00 | Jenkinsfile + shared libraries |
| Run Devin | 1:00 | Let it work |
| Show results | 0:30 | Generated workflow |
| Total | 3:00 | Keep it tight |

---

**Pro Tips:**
- Practice the demo at least twice
- Have backup terminals ready
- Keep services running during demo (don't restart)
- Use large fonts for better visibility
- Prepare for "what if" questions

Ready to impress! 🚀
