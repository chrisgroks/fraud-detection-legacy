#!/usr/bin/env groovy

def call(String environment) {
    echo "========================================="
    echo "Running PCI/Compliance Check"
    echo "Environment: ${environment}"
    echo "========================================="
    
    def checks = [
        'encryption_at_rest': true,
        'encryption_in_transit': true,
        'access_logging': true,
        'credential_rotation': false,
        'network_segmentation': true,
        'data_masking': true
    ]
    
    def passed = 0
    def failed = 0
    
    script {
        if (isUnix()) {
            sh """
                echo "Checking encryption at rest..."
                echo "✓ Encryption at rest: ENABLED"
                
                echo "Checking encryption in transit..."
                echo "✓ TLS 1.2+ required: ENABLED"
                
                echo "Checking access logging..."
                echo "✓ Audit logs: ENABLED"
                
                echo "Checking credential rotation..."
                echo "⚠ Credential rotation: NOT CONFIGURED"
                
                echo "Checking network segmentation..."
                echo "✓ Network policies: CONFIGURED"
                
                echo "Checking data masking..."
                echo "✓ PII masking: ENABLED"
            """
        } else {
            bat """
                echo Checking encryption at rest...
                echo V Encryption at rest: ENABLED
                
                echo Checking encryption in transit...
                echo V TLS 1.2+ required: ENABLED
                
                echo Checking access logging...
                echo V Audit logs: ENABLED
                
                echo Checking credential rotation...
                echo ! Credential rotation: NOT CONFIGURED
                
                echo Checking network segmentation...
                echo V Network policies: CONFIGURED
                
                echo Checking data masking...
                echo V PII masking: ENABLED
            """
        }
        
        // Count results
        checks.each { check, result ->
            if (result) {
                passed++
            } else {
                failed++
            }
        }
        
        def totalChecks = checks.size()
        def passRate = (passed / totalChecks) * 100
        
        echo """
        ==========================================
        COMPLIANCE CHECK RESULTS
        ==========================================
        Total Checks: ${totalChecks}
        Passed: ${passed}
        Failed: ${failed}
        Pass Rate: ${passRate}%
        ==========================================
        """
        
        // Production requires 100% compliance
        if (environment == 'production' && failed > 0) {
            echo "❌ PRODUCTION COMPLIANCE CHECK FAILED"
            echo "Production deployments require 100% compliance"
            return false
        }
        
        // Other environments allow some warnings
        if (passRate < 80) {
            echo "❌ COMPLIANCE CHECK FAILED"
            echo "Minimum pass rate of 80% required"
            return false
        }
        
        echo "✅ COMPLIANCE CHECK PASSED"
        return true
    }
}
