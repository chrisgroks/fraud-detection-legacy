# Fraud Detection Legacy System

![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)
![Demo Status](https://img.shields.io/badge/Demo-Ready-brightgreen)
![Jenkins Pipeline](https://img.shields.io/badge/Jenkins-448%20lines-red)
![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-Migration-blue)

> **Demo Job #4** - Showcase migration of complex Jenkins pipeline to GitHub Actions

**Purpose**: Demonstrate migration of a complex, real-world Jenkins pipeline with shared libraries, approval gates, and multi-stage deployments to GitHub Actions.

## 📑 Table of Contents

- [The "Customer's Nightmare" Demo](#-the-customers-nightmare-demo)
- [Architecture](#️-architecture)
- [Prerequisites & System Requirements](#-prerequisites--system-requirements)
- [Quick Start](#-quick-start)
- [API Documentation](#-api-documentation)
- [Testing](#-testing)
- [Pipeline Stages](#-pipeline-stages)
- [Migration Pain Points](#-migration-pain-points)
- [Troubleshooting](#-troubleshooting)
- [FAQ](#-faq)
- [Demo Narrative](#-demo-narrative)
- [Performance Metrics](#-performance-metrics)
- [Success Metrics](#-success-metrics)
- [Known Issues](#-known-issues-by-design)
- [Additional Documentation](#-additional-documentation)
- [Contributing](#-contributing)
- [License](#-license)
- [Learning Resources](#-learning-resources)

---

## 🎯 The "Customer's Nightmare" Demo

This is a deliberately complex legacy system showcasing the typical migration challenges customers face:

- **448-line Jenkinsfile** with 17 stages
- **3 custom shared library functions**
- **Manual approval gates** for production
- **Docker-in-Docker** for integration tests
- **Scattered credentials** across multiple stages
- **Platform-specific logic** (`isUnix()` checks)
- **Complex conditionals** and nested parallel stages
- **Hard-coded environment URLs** and configuration

### The Application (Intentionally Simple)

The application code is minimal by design - just enough to justify the complex pipeline:

- **Rule Engine**: Spring Boot service (~100 lines) - evaluates fraud risk
- **Model Service**: Flask service (~50 lines) - fake ML predictions

### The Pipeline (Intentionally Complex)

The Jenkins pipeline is the star of the show - 448 lines of deliberate complexity that represents real-world legacy systems.

---

## 🏗️ Architecture

```
fraud-detection-legacy/
├── Jenkinsfile                          # 448 lines - THE NIGHTMARE
├── vars/                                # Jenkins shared library
│   ├── deployModel.groovy               # Custom deployment logic
│   ├── notifyTeam.groovy                # Slack/email notifications
│   └── runComplianceCheck.groovy        # PCI/compliance validation
├── jenkins-demo/
│   ├── docker-compose.yml               # Local Jenkins setup
│   └── plugins.txt                      # Required Jenkins plugins
├── rule-engine/                         # Java Spring Boot service
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
├── model-service/                       # Python Flask ML service
│   ├── requirements.txt
│   ├── Dockerfile
│   ├── app.py
│   └── test_model.py
├── integration-tests/
│   ├── docker-compose.test.yml          # Kafka + Redis for tests
│   └── run_integration_tests.sh
└── deployment/
    ├── dev-config.properties
    ├── staging-config.properties
    └── prod-config.properties
```

### Technology Stack

| Component | Technology | Version | Purpose |
|-----------|-----------|---------|---------|
| **Rule Engine** | Java + Spring Boot | 11 / 2.7.x | REST API for fraud rule evaluation |
| **Model Service** | Python + Flask | 3.9+ / 2.3.x | ML prediction endpoint (simulated) |
| **Build Tool (Java)** | Maven | 3.8 | Dependency management & build |
| **Build Tool (Python)** | pip | Latest | Package installation |
| **CI/CD** | Jenkins | LTS (JDK 11) | Current pipeline (to be migrated) |
| **Containerization** | Docker | 20.10+ | Application packaging |
| **Orchestration** | Docker Compose | 2.0+ | Multi-service testing |
| **Message Queue** | Kafka | 7.4.0 | Transaction streaming (integration tests) |
| **Cache** | Redis | 7 | Session/data caching (integration tests) |
| **Testing (Java)** | JUnit | 5.x | Unit testing framework |
| **Testing (Python)** | pytest | Latest | Unit testing framework |

---

## 💻 Prerequisites & System Requirements

### Required Software
- **Docker** 20.10+ & **Docker Compose** 2.0+
- **Java** 11 or higher (for local development)
- **Maven** 3.6+ (for local development)
- **Python** 3.9+ (for local development)
- **Git** 2.30+

### System Requirements
| Resource | Minimum | Recommended |
|----------|---------|-------------|
| **CPU** | 2 cores | 4 cores |
| **RAM** | 4 GB | 8 GB |
| **Disk Space** | 5 GB | 10 GB |
| **Network** | Internet connection for Maven/PyPI dependencies | - |

### Port Requirements
The following ports must be available:
- `8080` - Rule Engine service
- `5000` - Model Service
- `9092` - Kafka (integration tests)
- `6379` - Redis (integration tests)
- `2181` - Zookeeper (integration tests)

---

## 🚀 Quick Start

### Prerequisites

- Docker & Docker Compose
- Java 11+ (for local development)
- Python 3.9+ (for local development)
- Maven 3.6+ (for local development)

### Option 1: Run Services Locally

**Rule Engine (Java Spring Boot)**:
```bash
cd rule-engine
mvn clean test
mvn spring-boot:run
```

**Model Service (Python Flask)**:
```bash
cd model-service
pip install -r requirements.txt
pytest test_model.py
python app.py
```

### Option 2: Run with Docker

```bash
# Build images
docker build -t fraud-rule-engine rule-engine/
docker build -t fraud-model-service model-service/

# Run containers
docker run -p 8080:8080 fraud-rule-engine
docker run -p 5000:5000 fraud-model-service
```

### Option 3: Run Jenkins Pipeline

```bash
cd jenkins-demo
docker-compose up -d

# Access Jenkins at http://localhost:8080
# Default credentials: admin/admin (configure on first run)
```

---

## 🧪 Testing

### Unit Tests

**Java**:
```bash
cd rule-engine
mvn test
```

**Python**:
```bash
cd model-service
pytest test_model.py
```

### Integration Tests

```bash
cd integration-tests
docker-compose -f docker-compose.test.yml up -d
sleep 30
./run_integration_tests.sh
docker-compose -f docker-compose.test.yml down
```

### Manual API Testing

**Rule Engine**:
```bash
# Health check
curl http://localhost:8080/health

# Low risk transaction
curl -X POST http://localhost:8080/api/check-transaction \
  -H 'Content-Type: application/json' \
  -d '{"transactionId":"test-001","amount":100,"country":"US","hour":14,"merchantNew":false}'

# High risk transaction
curl -X POST http://localhost:8080/api/check-transaction \
  -H 'Content-Type: application/json' \
  -d '{"transactionId":"test-002","amount":15000,"country":"RU","hour":3,"merchantNew":true}'
```

**Model Service**:
```bash
# Health check
curl http://localhost:5000/health

# ML prediction
curl -X POST http://localhost:5000/predict \
  -H 'Content-Type: application/json' \
  -d '{"amount":5000,"merchant":"Test Store"}'
```

---

## 📡 API Documentation

### Rule Engine API

**Base URL**: `http://localhost:8080`

#### POST /api/check-transaction
Evaluates a transaction for fraud risk using business rules.

**Request Body**:
```json
{
  "transactionId": "test-001",
  "amount": 15000,
  "country": "RU",
  "hour": 3,
  "merchantNew": true
}
```

**Response** (200 OK):
```json
{
  "riskScore": 85,
  "riskLevel": "HIGH",
  "transactionId": "test-001",
  "approved": false
}
```

**Risk Scoring Rules**:
- High amount (>$10,000): +30 points
- Foreign country (not US/CA/UK): +25 points
- Late night (10pm-6am): +20 points
- New merchant: +15 points
- **Approved**: `riskScore < 70`

**Risk Levels**:
- `LOW`: score < 40
- `MEDIUM`: score 40-69
- `HIGH`: score ≥ 70

#### GET /health
Health check endpoint.

**Response** (200 OK):
```json
{
  "status": "UP",
  "service": "fraud-rule-engine"
}
```

---

### Model Service API

**Base URL**: `http://localhost:5000`

#### POST /predict
ML-based fraud prediction (simulated).

**Request Body**:
```json
{
  "amount": 5000,
  "merchant": "Test Store",
  "category": "electronics"
}
```

**Response** (200 OK):
```json
{
  "ml_risk_score": 67.23,
  "model_version": "1.0.0",
  "confidence": 0.87
}
```

**Note**: This is a simulated ML service. The risk score is randomly generated with some variance based on transaction amount.

#### GET /health
Health check endpoint.

**Response** (200 OK):
```json
{
  "status": "UP",
  "service": "fraud-ml-model"
}
```

---

## 📋 Pipeline Stages

The Jenkinsfile contains 17 stages showcasing real-world complexity:

1. **Checkout** - SCM checkout
2. **Parallel Build** - Java (Maven) + Python (pip)
3. **Unit Tests** - JUnit + pytest
4. **Code Quality** - Checkstyle + PMD
5. **Security Scans** - OWASP + Safety + Custom compliance
6. **Build Docker Images** - Multi-platform builds
7. **Integration Tests** - Docker-in-Docker with Kafka/Redis
8. **Deploy to Dev** - Using shared library
9. **Smoke Tests Dev** - Health checks
10. **Deploy to Staging** - Conditional on main branch
11. **Integration Tests Staging** - Full API tests
12. **Manual Approval Gate** ⭐ - 2-hour timeout
13. **Production Compliance Check** ⭐ - Shared library
14. **Deploy to Production** ⭐ - Conditional deployment
15. **Smoke Tests Prod** - With retries
16. **Archive Artifacts** - JARs and test reports
17. **Notify Team** - Slack/email via shared library

---

## 🔥 Migration Pain Points

These are the challenges that make this demo realistic:

### 1. Shared Libraries
```groovy
@Library('fraud-detection-lib@v1.0') _
```
- Custom functions: `deployModel()`, `notifyTeam()`, `runComplianceCheck()`
- **Challenge**: Convert to reusable workflows or composite actions

### 2. Manual Approval Gates
```groovy
input(
    message: 'Deploy to Production?',
    ok: 'Deploy',
    submitter: 'deploy-team,managers'
)
```
- **Challenge**: GitHub environments with required reviewers

### 3. Scattered Credentials
```groovy
withCredentials([
    string(credentialsId: 'dev-db-password', variable: 'DB_PASS'),
    usernamePassword(credentialsId: 'kafka-creds', ...)
])
```
- **Challenge**: Migrate to GitHub secrets with proper scoping

### 4. Docker-in-Docker
```groovy
agent {
    docker {
        image 'docker:dind'
        args '--privileged'
    }
}
```
- **Challenge**: Service containers or setup-docker action

### 5. Platform-Specific Logic
```groovy
if (isUnix()) {
    sh './gradlew test'
} else {
    bat 'gradlew.bat test'
}
```
- **Challenge**: Remove (GHA Linux by default) or use `runner.os`

### 6. Complex Conditionals
```groovy
when {
    allOf {
        branch 'main'
        not { changelog '.*\\[skip-ci\\].*' }
        expression { env.DEPLOY_ENABLED == 'true' }
    }
}
```
- **Challenge**: Translate to `if:` conditions in GHA

### 7. Hard-coded URLs & Paths
- Environment URLs scattered throughout
- **Challenge**: Environment variables and GitHub environments

---

## 🔧 Troubleshooting

### Services Won't Start

**Problem**: Port already in use
```bash
lsof -i :8080
lsof -i :5000

kill -9 <PID>
```

**Problem**: Maven build fails
```bash
rm -rf ~/.m2/repository
cd rule-engine
mvn clean install -U
```

**Problem**: Python dependencies fail
```bash
cd model-service
rm -rf venv
python3 -m venv venv
source venv/bin/activate
pip install --upgrade pip
pip install -r requirements.txt
```

### Docker Issues

**Problem**: Docker Compose fails to start
```bash
docker-compose -f integration-tests/docker-compose.test.yml down -v
docker system prune -f

docker-compose -f integration-tests/docker-compose.test.yml build --no-cache
docker-compose -f integration-tests/docker-compose.test.yml up -d
```

**Problem**: Integration tests timeout
```bash
sleep 60

curl http://localhost:8080/health
curl http://localhost:5000/health
docker-compose -f integration-tests/docker-compose.test.yml ps
```

### Jenkins Issues

**Problem**: Jenkins won't start
```bash
cd jenkins-demo
docker-compose down
docker volume rm jenkins-demo_jenkins-data
docker-compose up -d

docker logs -f fraud-jenkins
```

**Problem**: Can't access Jenkins UI
- Ensure you're using the correct URL: `http://localhost:8080/jenkins/` (note the `/jenkins/` prefix)
- Check if the container is running: `docker ps | grep jenkins`

---

## ❓ FAQ

### General Questions

**Q: Is this a real production fraud detection system?**  
A: No. This is intentionally a demo project to showcase Jenkins pipeline migration challenges. The application code is minimal by design - the focus is on the complex 448-line Jenkins pipeline.

**Q: Why are there so many anti-patterns in the code?**  
A: The anti-patterns (hard-coded URLs, platform-specific logic, no error handling, magic sleeps) are **intentionally included** to make the demo realistic. Real-world legacy systems have these issues, and they make the migration more challenging and impressive.

**Q: Can I use this for my actual fraud detection system?**  
A: No. The ML model is simulated (random numbers), and the rule logic is oversimplified. This is purely for demonstration purposes.

### Demo Questions

**Q: How long does the Devin migration take?**  
A: Approximately 3 minutes for the complete migration of the 448-line Jenkinsfile to a clean GitHub Actions workflow.

**Q: What makes this migration challenging?**  
A: The complexity comes from 3 custom shared libraries, manual approval gates, Docker-in-Docker integration tests, platform-specific logic (15+ `isUnix()` checks), scattered credentials across 6 different sets, and complex nested conditionals.

**Q: What's the time savings compared to manual migration?**  
A: Manual migration typically takes 5-7 days. Devin completes it in 3 minutes - a 99%+ time reduction.

### Technical Questions

**Q: Why does the integration test use a 45-second sleep?**  
A: This is an intentional anti-pattern showing poor synchronization. Real systems shouldn't use magic sleeps - they should check service readiness explicitly.

**Q: Are the shared libraries included in this repo?**  
A: Yes, they're in the `vars/` directory: `deployModel.groovy`, `notifyTeam.groovy`, and `runComplianceCheck.groovy`.

**Q: Does the Jenkins pipeline actually work?**  
A: Yes! You can run it locally using `cd jenkins-demo && docker-compose up -d`. However, some stages will fail because they reference external systems (deployment targets, Slack webhooks, etc.).

**Q: Can I see the GitHub Actions workflow that Devin generates?**  
A: The generated workflow is not included in this repo (it's created during the demo). However, MIGRATION_COMPARISON.md shows the expected translation patterns.

---

## 🎬 Demo Narrative

> **"This is our fraud detection system - a legacy monster.**
> 
> 448 lines of Jenkins pipeline. 17 stages. 3 custom shared libraries.
> Manual approval gates. Docker-in-Docker. Platform-specific logic everywhere.
> 
> Traditional migration? 5+ days of manual work. Breaks on edge cases.
> Error-prone. Expensive.
>
> **Watch Devin migrate this in 3 minutes.**
> 
> It handles the shared libraries. Converts approval gates to GitHub environments.
> Migrates credentials properly. Removes platform logic. Simplifies conditionals.
> 
> Complete, tested, ready to run."

---

## ⚡ Performance Metrics

### Build & Test Times
| Task | Duration | Notes |
|------|----------|-------|
| Maven build | ~4 seconds | Clean package (excluding tests) |
| Maven tests | ~1.3 seconds | 4 unit tests |
| Python tests | ~0.2 seconds | 3 unit tests |
| Docker build (Java) | ~77 seconds | Multi-stage build with dependency download |
| Docker build (Python) | ~8 seconds | Simple pip install |
| Integration test suite | ~45 seconds | Includes 45s startup wait (anti-pattern) |
| Jenkins startup | ~30 seconds | Until UI is accessible |

### Resource Usage
| Component | CPU | Memory | Disk |
|-----------|-----|--------|------|
| Rule Engine | < 1 core | ~512 MB | ~200 MB |
| Model Service | < 0.5 core | ~128 MB | ~100 MB |
| Jenkins | 1-2 cores | ~2 GB | ~2 GB |
| Integration Tests | 2-3 cores | ~4 GB | ~3 GB |
| **Total (all running)** | **~4 cores** | **~7 GB** | **~5 GB** |

### Pipeline Execution (Estimated)
| Stage | Estimated Duration |
|-------|-------------------|
| Checkout | 5-10 seconds |
| Parallel Build | 30-45 seconds |
| Unit Tests | 15-20 seconds |
| Code Quality | 20-30 seconds |
| Security Scans | 45-60 seconds |
| Build Docker Images | 90-120 seconds |
| Integration Tests | 90-120 seconds |
| Deploy to Dev | 30-45 seconds |
| Smoke Tests | 15-20 seconds |
| **Total (happy path)** | **6-8 minutes** |

*Note: Times are approximate and vary based on system resources and network speed.*

---

## 📊 Success Metrics

- ✅ **448-line Jenkinsfile** successfully created
- ✅ **3 shared library functions** implemented
- ✅ **17 pipeline stages** with realistic complexity
- ✅ **2 services** (Java + Python) with tests
- ✅ **Integration tests** with Docker Compose
- ✅ **Manual approval gates** demonstrated
- ✅ **Docker-in-Docker** setup
- ✅ **Multiple environments** (dev/staging/prod)

---

## 🐛 Known Issues (By Design)

These are **intentional anti-patterns** included to make the demo realistic and showcase the challenges that real-world legacy systems face:

### Code Quality Anti-Patterns
1. ❌ **Magic sleep statements** (45 seconds in tests, 10 seconds in deployments)
   - **Why it's bad**: No guarantee services are actually ready
   - **Better approach**: Poll health endpoints with timeout
   - **Where**: `run_integration_tests.sh`, `deployModel.groovy`

2. ❌ **No error handling** in shared libraries
   - **Why it's bad**: Scripts can fail silently, leaving deployments in unknown state
   - **Better approach**: Wrap commands in try-catch, check exit codes
   - **Where**: All files in `vars/` directory

3. ❌ **Hard-coded secrets** in comments
   - **Why it's bad**: Security risk, even if commented out
   - **Better approach**: Use credential managers, never commit secrets
   - **Where**: `notifyTeam.groovy` (Slack webhook), `runComplianceCheck.groovy`

### Architecture Anti-Patterns
4. ❌ **Copy-paste code** across shared libraries
   - **Why it's bad**: Violates DRY principle, hard to maintain
   - **Better approach**: Extract common functions to utility library
   - **Where**: Platform checks repeated in all `vars/*.groovy` files

5. ❌ **Unclear naming** and poor documentation
   - **Why it's bad**: Makes code hard to understand and modify
   - **Better approach**: Descriptive names, clear comments explaining "why"
   - **Where**: Generic stage names like "Parallel Build", magic numbers

6. ❌ **Missing cleanup** on failure
   - **Why it's bad**: Containers/resources leak, eventual system exhaustion
   - **Better approach**: Use try-finally blocks, post-failure cleanup
   - **Where**: Integration test stages

### Pipeline Anti-Patterns
7. ❌ **No timeouts** on most stages
   - **Why it's bad**: Stages can hang forever, blocking the pipeline
   - **Better approach**: Set reasonable timeouts on all stages
   - **Where**: Most stages except the overall pipeline timeout

8. ❌ **Environment coupling** - dev/staging/prod logic intertwined
   - **Why it's bad**: Makes testing difficult, increases complexity
   - **Better approach**: Separate environment configs, consistent deployment logic
   - **Where**: Throughout Jenkinsfile, especially in deployment stages

9. ❌ **Platform-specific logic everywhere** (15+ `isUnix()` checks)
   - **Why it's bad**: Reduces portability, increases maintenance burden
   - **Better approach**: Use platform-agnostic tools or containerize
   - **Where**: Every stage with shell commands

10. ❌ **Hard-coded URLs and paths**
    - **Why it's bad**: Not portable, environment-specific
    - **Better approach**: Environment variables, configuration files
    - **Where**: `Jenkinsfile` environment block, `deployModel.groovy`

**These issues are not bugs - they're features of this demo!** They represent the reality of legacy systems and make the migration challenge more impressive when Devin resolves them automatically.

---

## 📚 Additional Documentation

- [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Complete project overview and deliverables
- [QUICK_START.md](QUICK_START.md) - 3-minute demo script with step-by-step instructions
- [MIGRATION_COMPARISON.md](MIGRATION_COMPARISON.md) - Detailed Jenkins vs GitHub Actions comparison
- [TEST_RESULTS.md](TEST_RESULTS.md) - Complete test execution results and validation

---

## 🤝 Contributing

This is a demo project - not accepting contributions. Use it as a reference for your own migration demos.

---

## 📝 License

MIT License - Use this for demos and workshops.

---

## 🎓 Learning Resources

- [Jenkins Pipeline Syntax](https://www.jenkins.io/doc/book/pipeline/syntax/)
- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Shared Libraries in Jenkins](https://www.jenkins.io/doc/book/pipeline/shared-libraries/)
- [GitHub Reusable Workflows](https://docs.github.com/en/actions/using-workflows/reusing-workflows)

---

**Demo Status**: ✅ Complete and ready for presentation
