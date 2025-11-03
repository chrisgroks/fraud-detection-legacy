#!/usr/bin/env groovy

def call(String status, String message) {
    echo "========================================="
    echo "Sending notification"
    echo "Status: ${status}"
    echo "Message: ${message}"
    echo "========================================="
    
    // Hard-coded Slack webhook URL - SECURITY ISSUE (placeholder for demo)
    def slackWebhook = 'https://hooks.example.com/webhook/slack/TEAM_ID/CHANNEL_ID/SECRET_TOKEN'
    
    // Hard-coded email list
    def emailRecipients = 'fraud-team@bank.com,devops@bank.com'
    
    def color = status == 'SUCCESS' ? 'good' : 'danger'
    def emoji = status == 'SUCCESS' ? ':white_check_mark:' : ':x:'
    
    script {
        // Mock Slack notification
        if (isUnix()) {
            sh """
                echo "Sending Slack notification to ${slackWebhook}"
                echo '{"text": "${emoji} ${status}: ${message}"}' | head -c 100
            """
        } else {
            bat """
                echo Sending Slack notification to ${slackWebhook}
                echo {"text": "${emoji} ${status}: ${message}"}
            """
        }
        
        // Mock email notification
        echo "Sending email to: ${emailRecipients}"
        echo "Subject: [Jenkins] Fraud Detection Pipeline - ${status}"
        echo "Body: ${message}"
        
        // Custom formatting with no abstraction
        def buildUrl = "${env.BUILD_URL}"
        def gitCommit = "${env.GIT_COMMIT?.take(7) ?: 'unknown'}"
        
        echo """
        ==========================================
        BUILD NOTIFICATION
        ==========================================
        Status: ${status}
        Build: ${env.BUILD_NUMBER}
        Commit: ${gitCommit}
        Branch: ${env.BRANCH_NAME ?: 'N/A'}
        URL: ${buildUrl}
        Message: ${message}
        ==========================================
        """
    }
    
    return true
}
