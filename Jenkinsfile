@Library('fraud-detection-lib@v1.0') _

pipeline {
    agent any
    
    environment {
        // Hard-coded environment URLs - BAD PRACTICE
        DEV_URL = 'http://dev-fraud.internal.bank.com:8080'
        STAGING_URL = 'http://staging-fraud.internal.bank.com:8080'
        PROD_URL = 'https://fraud.bank.com'
        
        // Hard-coded credentials references
        DOCKER_REGISTRY = 'registry.internal.bank.com'
        DEPLOY_ENABLED = 'true'
        
        // Magic numbers everywhere
        TIMEOUT_SECONDS = '300'
        RETRY_COUNT = '3'
    }
    
    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        disableConcurrentBuilds()
        timeout(time: 2, unit: 'HOURS')
    }
    
    stages {
        stage('Checkout') {
            steps {
                echo "Checking out code from SCM"
                checkout scm
                script {
                    // Unclear variable usage
                    env.BUILD_VERSION = "${env.BUILD_NUMBER}-${env.GIT_COMMIT?.take(7) ?: 'unknown'}"
                    echo "Build version: ${env.BUILD_VERSION}"
                }
            }
        }
        
        stage('Parallel Build') {
            parallel {
                stage('Build Java') {
                    agent {
                        docker {
                            image 'maven:3.8-openjdk-11'
                            args '-v $HOME/.m2:/root/.m2'
                        }
                    }
                    steps {
                        dir('rule-engine') {
                            script {
                                // Platform-specific logic
                                if (isUnix()) {
                                    sh 'mvn clean compile -DskipTests'
                                } else {
                                    bat 'mvn clean compile -DskipTests'
                                }
                            }
                            // Magic sleep - NO EXPLANATION
                            sleep 10
                        }
                    }
                }
                
                stage('Build Python') {
                    agent {
                        docker {
                            image 'python:3.9-slim'
                        }
                    }
                    steps {
                        dir('model-service') {
                            script {
                                if (isUnix()) {
                                    sh '''
                                        pip install --upgrade pip
                                        pip install -r requirements.txt
                                    '''
                                } else {
                                    bat '''
                                        pip install --upgrade pip
                                        pip install -r requirements.txt
                                    '''
                                }
                            }
                        }
                    }
                }
            }
        }
        
        stage('Unit Tests') {
            parallel {
                stage('Java Tests') {
                    agent {
                        docker {
                            image 'maven:3.8-openjdk-11'
                            args '-v $HOME/.m2:/root/.m2'
                        }
                    }
                    steps {
                        dir('rule-engine') {
                            script {
                                if (isUnix()) {
                                    sh 'mvn test'
                                } else {
                                    bat 'mvn test'
                                }
                            }
                        }
                    }
                    post {
                        always {
                            junit 'rule-engine/target/surefire-reports/*.xml'
                        }
                    }
                }
                
                stage('Python Tests') {
                    agent {
                        docker {
                            image 'python:3.9-slim'
                        }
                    }
                    steps {
                        dir('model-service') {
                            script {
                                if (isUnix()) {
                                    sh '''
                                        pip install -r requirements.txt
                                        pytest test_model.py --junitxml=test-results.xml
                                    '''
                                } else {
                                    bat '''
                                        pip install -r requirements.txt
                                        pytest test_model.py --junitxml=test-results.xml
                                    '''
                                }
                            }
                        }
                    }
                    post {
                        always {
                            junit 'model-service/test-results.xml'
                        }
                    }
                }
            }
        }
        
        stage('Code Quality') {
            parallel {
                stage('Checkstyle') {
                    agent {
                        docker {
                            image 'maven:3.8-openjdk-11'
                        }
                    }
                    steps {
                        dir('rule-engine') {
                            script {
                                if (isUnix()) {
                                    sh 'mvn checkstyle:check || true'
                                } else {
                                    bat 'mvn checkstyle:check || true'
                                }
                            }
                        }
                    }
                }
                
                stage('PMD') {
                    agent {
                        docker {
                            image 'maven:3.8-openjdk-11'
                        }
                    }
                    steps {
                        dir('rule-engine') {
                            script {
                                if (isUnix()) {
                                    sh 'mvn pmd:pmd || true'
                                } else {
                                    bat 'mvn pmd:pmd || true'
                                }
                            }
                        }
                    }
                }
            }
        }
        
        stage('Security Scans') {
            parallel {
                stage('OWASP Dependency Check') {
                    steps {
                        echo "Running OWASP dependency check..."
                        // Mocked - would take too long for demo
                        sleep 5
                        echo "OWASP check complete (mocked)"
                    }
                }
                
                stage('Python Safety Check') {
                    agent {
                        docker {
                            image 'python:3.9-slim'
                        }
                    }
                    steps {
                        dir('model-service') {
                            script {
                                if (isUnix()) {
                                    sh '''
                                        pip install safety
                                        safety check --json || true
                                    '''
                                } else {
                                    bat '''
                                        pip install safety
                                        safety check --json || true
                                    '''
                                }
                            }
                        }
                    }
                }
                
                stage('Custom Compliance') {
                    steps {
                        script {
                            // Using shared library - hard to migrate
                            runComplianceCheck('build')
                        }
                    }
                }
            }
        }
        
        stage('Build Docker Images') {
            agent {
                docker {
                    image 'docker:dind'
                    args '--privileged -v /var/run/docker.sock:/var/run/docker.sock'
                }
            }
            steps {
                script {
                    withCredentials([usernamePassword(
                        credentialsId: 'docker-registry-creds',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )]) {
                        // Hard-coded image names
                        if (isUnix()) {
                            sh """
                                docker login -u \$DOCKER_USER -p \$DOCKER_PASS ${DOCKER_REGISTRY}
                                docker build -t ${DOCKER_REGISTRY}/rule-engine:${BUILD_VERSION} rule-engine/
                                docker build -t ${DOCKER_REGISTRY}/model-service:${BUILD_VERSION} model-service/
                                docker push ${DOCKER_REGISTRY}/rule-engine:${BUILD_VERSION}
                                docker push ${DOCKER_REGISTRY}/model-service:${BUILD_VERSION}
                            """
                        } else {
                            bat """
                                docker login -u %DOCKER_USER% -p %DOCKER_PASS% ${DOCKER_REGISTRY}
                                docker build -t ${DOCKER_REGISTRY}/rule-engine:${BUILD_VERSION} rule-engine/
                                docker build -t ${DOCKER_REGISTRY}/model-service:${BUILD_VERSION} model-service/
                                docker push ${DOCKER_REGISTRY}/rule-engine:${BUILD_VERSION}
                                docker push ${DOCKER_REGISTRY}/model-service:${BUILD_VERSION}
                            """
                        }
                    }
                }
            }
        }
        
        stage('Integration Tests') {
            agent {
                docker {
                    image 'docker:dind'
                    args '--privileged -v /var/run/docker.sock:/var/run/docker.sock'
                }
            }
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                            cd integration-tests
                            docker-compose -f docker-compose.test.yml up -d
                            sleep 30
                            ./run_integration_tests.sh || true
                            docker-compose -f docker-compose.test.yml down
                        '''
                    } else {
                        bat '''
                            cd integration-tests
                            docker-compose -f docker-compose.test.yml up -d
                            timeout /t 30
                            call run_integration_tests.bat
                            docker-compose -f docker-compose.test.yml down
                        '''
                    }
                }
            }
        }
        
        stage('Deploy to Dev') {
            steps {
                script {
                    withCredentials([
                        string(credentialsId: 'dev-db-password', variable: 'DB_PASS'),
                        usernamePassword(credentialsId: 'kafka-creds', usernameVariable: 'KAFKA_USER', passwordVariable: 'KAFKA_PASS')
                    ]) {
                        // Using shared library
                        deployModel('dev', env.BUILD_VERSION)
                    }
                }
            }
        }
        
        stage('Smoke Tests Dev') {
            steps {
                script {
                    sleep 15
                    if (isUnix()) {
                        sh """
                            curl -f ${DEV_URL}/health || exit 1
                            echo "Dev smoke tests passed"
                        """
                    } else {
                        bat """
                            curl -f ${DEV_URL}/health || exit 1
                            echo Dev smoke tests passed
                        """
                    }
                }
            }
        }
        
        stage('Deploy to Staging') {
            when {
                allOf {
                    expression { env.BRANCH_NAME == 'main' || env.BRANCH_NAME == 'master' }
                    not { changelog '.*\\[skip-ci\\].*' }
                }
            }
            steps {
                script {
                    withCredentials([
                        string(credentialsId: 'staging-db-password', variable: 'DB_PASS'),
                        usernamePassword(credentialsId: 'kafka-creds', usernameVariable: 'KAFKA_USER', passwordVariable: 'KAFKA_PASS')
                    ]) {
                        deployModel('staging', env.BUILD_VERSION)
                    }
                }
            }
        }
        
        stage('Integration Tests Staging') {
            when {
                allOf {
                    expression { env.BRANCH_NAME == 'main' || env.BRANCH_NAME == 'master' }
                    not { changelog '.*\\[skip-ci\\].*' }
                }
            }
            steps {
                script {
                    sleep 20
                    if (isUnix()) {
                        sh """
                            curl -f ${STAGING_URL}/health
                            curl -X POST ${STAGING_URL}/api/check-transaction \\
                                -H 'Content-Type: application/json' \\
                                -d '{"transactionId":"test-123","amount":5000}'
                        """
                    } else {
                        bat """
                            curl -f ${STAGING_URL}/health
                            curl -X POST ${STAGING_URL}/api/check-transaction -H "Content-Type: application/json" -d "{\\"transactionId\\":\\"test-123\\",\\"amount\\":5000}"
                        """
                    }
                }
            }
        }
        
        stage('Manual Approval Gate') {
            when {
                allOf {
                    branch 'main'
                    expression { env.DEPLOY_ENABLED == 'true' }
                }
            }
            steps {
                script {
                    timeout(time: 2, unit: 'HOURS') {
                        input(
                            message: 'Deploy to Production?',
                            ok: 'Deploy',
                            submitter: 'deploy-team,managers'
                        )
                    }
                }
            }
        }
        
        stage('Production Compliance Check') {
            when {
                branch 'main'
            }
            steps {
                script {
                    // Shared library call
                    def complianceResult = runComplianceCheck('production')
                    if (!complianceResult) {
                        error "Production compliance check failed!"
                    }
                }
            }
        }
        
        stage('Deploy to Production') {
            when {
                allOf {
                    branch 'main'
                    expression { env.DEPLOY_ENABLED == 'true' }
                }
            }
            steps {
                script {
                    withCredentials([
                        string(credentialsId: 'prod-db-password', variable: 'DB_PASS'),
                        usernamePassword(credentialsId: 'prod-kafka-creds', usernameVariable: 'KAFKA_USER', passwordVariable: 'KAFKA_PASS'),
                        string(credentialsId: 'prod-api-key', variable: 'API_KEY')
                    ]) {
                        deployModel('production', env.BUILD_VERSION)
                    }
                }
            }
        }
        
        stage('Smoke Tests Prod') {
            when {
                branch 'main'
            }
            steps {
                script {
                    sleep 30
                    retry(3) {
                        if (isUnix()) {
                            sh """
                                curl -f ${PROD_URL}/health || exit 1
                            """
                        } else {
                            bat """
                                curl -f ${PROD_URL}/health || exit 1
                            """
                        }
                    }
                }
            }
        }
        
        stage('Archive Artifacts') {
            steps {
                script {
                    archiveArtifacts artifacts: '**/target/*.jar,**/build/libs/*.jar', allowEmptyArchive: true
                    archiveArtifacts artifacts: '**/test-results.xml,**/surefire-reports/*.xml', allowEmptyArchive: true
                }
            }
        }
    }
    
    post {
        success {
            script {
                notifyTeam('SUCCESS', "Build ${env.BUILD_VERSION} completed successfully!")
            }
        }
        failure {
            script {
                notifyTeam('FAILURE', "Build ${env.BUILD_VERSION} failed!")
            }
        }
        always {
            // Missing cleanup - containers might be left running
            echo "Pipeline finished"
        }
    }
}
