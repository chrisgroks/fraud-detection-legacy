# Jenkins to GitHub Actions - Migration Comparison

This document shows how the complex Jenkins pipeline translates to GitHub Actions.

---

## Overview

| Aspect | Jenkins | GitHub Actions |
|--------|---------|----------------|
| **Pipeline Length** | 448 lines | ~200 lines (estimated) |
| **Shared Libraries** | 3 custom functions in `vars/` | Reusable workflows or composite actions |
| **Approval Gates** | `input` step | Environment protection rules |
| **Credentials** | `withCredentials` blocks | GitHub secrets |
| **Docker-in-Docker** | `docker:dind` agent | Service containers |
| **Parallel Execution** | `parallel` blocks | Job `strategy.matrix` |
| **Conditionals** | `when` blocks | `if` conditions |

---

## 1. Shared Libraries

### Jenkins (Current)
```groovy
@Library('fraud-detection-lib@v1.0') _

pipeline {
    stages {
        stage('Deploy') {
            steps {
                script {
                    deployModel('dev', env.BUILD_VERSION)
                }
            }
        }
    }
}
```

### GitHub Actions (Target)
```yaml
# .github/workflows/main.yml
jobs:
  deploy:
    uses: ./.github/workflows/deploy-model.yml
    with:
      environment: dev
      version: ${{ github.run_number }}
```

**OR** use composite actions:
```yaml
# .github/actions/deploy-model/action.yml
name: Deploy Model
inputs:
  environment:
    required: true
  version:
    required: true
runs:
  using: composite
  steps:
    - name: Deploy
      shell: bash
      run: |
        echo "Deploying to ${{ inputs.environment }}"
```

---

## 2. Manual Approval Gates

### Jenkins (Current)
```groovy
stage('Manual Approval Gate') {
    steps {
        timeout(time: 2, unit: 'HOURS') {
            input(
                message: 'Deploy to Production?',
                ok: 'Deploy',
                submitter: 'deploy-team,managers'
            )
        }
    }
}
```

### GitHub Actions (Target)
```yaml
jobs:
  deploy-production:
    runs-on: ubuntu-latest
    environment:
      name: production
      # Configure in GitHub UI:
      # - Required reviewers: deploy-team, managers
      # - Wait timer: up to 2 hours
    steps:
      - name: Deploy to Production
        run: echo "Deploying..."
```

**Setup**: Repository Settings → Environments → production → Required reviewers

---

## 3. Credentials Management

### Jenkins (Current)
```groovy
stage('Deploy') {
    steps {
        withCredentials([
            string(credentialsId: 'dev-db-password', variable: 'DB_PASS'),
            usernamePassword(
                credentialsId: 'kafka-creds',
                usernameVariable: 'KAFKA_USER',
                passwordVariable: 'KAFKA_PASS'
            )
        ]) {
            sh 'deploy.sh'
        }
    }
}
```

### GitHub Actions (Target)
```yaml
jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - name: Deploy
        env:
          DB_PASS: ${{ secrets.DEV_DB_PASSWORD }}
          KAFKA_USER: ${{ secrets.KAFKA_USER }}
          KAFKA_PASS: ${{ secrets.KAFKA_PASS }}
        run: ./deploy.sh
```

**Setup**: Repository Settings → Secrets and variables → Actions

---

## 4. Docker-in-Docker

### Jenkins (Current)
```groovy
stage('Integration Tests') {
    agent {
        docker {
            image 'docker:dind'
            args '--privileged -v /var/run/docker.sock:/var/run/docker.sock'
        }
    }
    steps {
        sh '''
            docker-compose -f docker-compose.test.yml up -d
            ./run_integration_tests.sh
            docker-compose -f docker-compose.test.yml down
        '''
    }
}
```

### GitHub Actions (Target)

**Option 1: Service Containers**
```yaml
jobs:
  integration-tests:
    runs-on: ubuntu-latest
    services:
      kafka:
        image: confluentinc/cp-kafka:7.4.0
        ports:
          - 9092:9092
      redis:
        image: redis:7-alpine
        ports:
          - 6379:6379
    steps:
      - name: Run Integration Tests
        run: ./run_integration_tests.sh
```

**Option 2: Docker Compose**
```yaml
jobs:
  integration-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Start services
        run: docker-compose -f docker-compose.test.yml up -d
      - name: Run tests
        run: ./run_integration_tests.sh
      - name: Stop services
        if: always()
        run: docker-compose -f docker-compose.test.yml down
```

---

## 5. Platform-Specific Logic

### Jenkins (Current)
```groovy
stage('Build') {
    steps {
        script {
            if (isUnix()) {
                sh 'mvn clean test'
            } else {
                bat 'mvn clean test'
            }
        }
    }
}
```

### GitHub Actions (Target)

**Option 1: Remove (Linux by default)**
```yaml
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Build
        run: mvn clean test
```

**Option 2: Keep multi-platform support**
```yaml
jobs:
  build:
    strategy:
      matrix:
        os: [ubuntu-latest, windows-latest, macos-latest]
    runs-on: ${{ matrix.os }}
    steps:
      - name: Build
        run: mvn clean test
```

---

## 6. Parallel Execution

### Jenkins (Current)
```groovy
stage('Parallel Build') {
    parallel {
        stage('Build Java') {
            steps {
                sh 'mvn clean compile'
            }
        }
        stage('Build Python') {
            steps {
                sh 'pip install -r requirements.txt'
            }
        }
    }
}
```

### GitHub Actions (Target)
```yaml
jobs:
  build-java:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '11'
      - name: Build Java
        run: mvn clean compile

  build-python:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-python@v4
        with:
          python-version: '3.9'
      - name: Build Python
        run: pip install -r requirements.txt
```

Jobs run in parallel by default!

---

## 7. Complex Conditionals

### Jenkins (Current)
```groovy
stage('Deploy to Production') {
    when {
        allOf {
            branch 'main'
            not { changelog '.*\\[skip-ci\\].*' }
            expression { env.DEPLOY_ENABLED == 'true' }
        }
    }
    steps {
        sh 'deploy.sh'
    }
}
```

### GitHub Actions (Target)
```yaml
jobs:
  deploy-production:
    runs-on: ubuntu-latest
    if: |
      github.ref == 'refs/heads/main' &&
      !contains(github.event.head_commit.message, '[skip-ci]') &&
      vars.DEPLOY_ENABLED == 'true'
    steps:
      - name: Deploy
        run: ./deploy.sh
```

---

## 8. Notifications

### Jenkins (Current)
```groovy
// In shared library: vars/notifyTeam.groovy
def call(String status, String message) {
    // Hard-coded Slack webhook
    sh """
        curl -X POST https://hooks.slack.com/... \
            -d '{"text": "${status}: ${message}"}'
    """
}

// In Jenkinsfile
post {
    success {
        notifyTeam('SUCCESS', "Build completed")
    }
}
```

### GitHub Actions (Target)
```yaml
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Build
        run: ./build.sh
      
      - name: Notify Success
        if: success()
        uses: slackapi/slack-github-action@v1
        with:
          webhook-url: ${{ secrets.SLACK_WEBHOOK }}
          payload: |
            {
              "text": "✅ SUCCESS: Build ${{ github.run_number }} completed"
            }
      
      - name: Notify Failure
        if: failure()
        uses: slackapi/slack-github-action@v1
        with:
          webhook-url: ${{ secrets.SLACK_WEBHOOK }}
          payload: |
            {
              "text": "❌ FAILURE: Build ${{ github.run_number }} failed"
            }
```

---

## 9. Artifact Management

### Jenkins (Current)
```groovy
post {
    always {
        archiveArtifacts artifacts: '**/target/*.jar', allowEmptyArchive: true
        junit '**/surefire-reports/*.xml'
    }
}
```

### GitHub Actions (Target)
```yaml
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Build
        run: mvn package
      
      - name: Upload JAR
        uses: actions/upload-artifact@v3
        with:
          name: application-jar
          path: target/*.jar
      
      - name: Publish Test Results
        uses: EnricoMi/publish-unit-test-result-action@v2
        if: always()
        with:
          files: '**/surefire-reports/*.xml'
```

---

## 10. Environment-Specific Configuration

### Jenkins (Current)
```groovy
environment {
    DEV_URL = 'http://dev-fraud.internal.bank.com:8080'
    STAGING_URL = 'http://staging-fraud.internal.bank.com:8080'
    PROD_URL = 'https://fraud.bank.com'
}
```

### GitHub Actions (Target)
```yaml
jobs:
  deploy:
    runs-on: ubuntu-latest
    environment: ${{ matrix.env }}
    strategy:
      matrix:
        include:
          - env: dev
            url: http://dev-fraud.internal.bank.com:8080
          - env: staging
            url: http://staging-fraud.internal.bank.com:8080
          - env: production
            url: https://fraud.bank.com
    steps:
      - name: Deploy to ${{ matrix.env }}
        run: echo "Deploying to ${{ matrix.url }}"
```

**OR** use environment variables:
```yaml
env:
  DEV_URL: http://dev-fraud.internal.bank.com:8080
  STAGING_URL: http://staging-fraud.internal.bank.com:8080
  PROD_URL: https://fraud.bank.com
```

---

## Migration Complexity Summary

| Feature | Difficulty | Notes |
|---------|-----------|-------|
| Basic stages | ⭐ | Direct 1:1 mapping |
| Parallel execution | ⭐ | Easier in GHA (default) |
| Conditionals | ⭐⭐ | Syntax changes but straightforward |
| Credentials | ⭐⭐ | Move to GitHub secrets |
| Shared libraries | ⭐⭐⭐ | Reusable workflows or composite actions |
| Approval gates | ⭐⭐⭐ | Environment protection rules |
| Docker-in-Docker | ⭐⭐⭐ | Service containers or docker-compose |
| Platform logic | ⭐ | Usually can remove |
| Complex conditionals | ⭐⭐ | More verbose but clearer |

---

## Key Improvements in GitHub Actions

✅ **Cleaner syntax** - YAML is more readable than Groovy  
✅ **Better parallelization** - Jobs run in parallel by default  
✅ **Rich marketplace** - 10,000+ pre-built actions  
✅ **Integrated secrets** - Built into GitHub  
✅ **Environment protection** - Native approval gates  
✅ **Matrix builds** - Easier multi-platform testing  
✅ **Better caching** - `actions/cache` is excellent  
✅ **Faster startup** - No agent provisioning delay  

---

## Estimated Migration Effort

**Manual Migration**: 5-7 days
- Understanding the Jenkins pipeline
- Translating shared libraries
- Setting up environments and secrets
- Testing each stage
- Debugging edge cases

**With Devin**: ~3 minutes
- Automated analysis and translation
- Smart handling of shared libraries
- Automatic environment setup recommendations
- Complete, tested, ready-to-run workflow

---

**Next Steps**: Use this comparison to guide the actual migration when ready.
