#!/usr/bin/env groovy

def call(String environment, String version) {
    echo "========================================="
    echo "Deploying to ${environment} environment"
    echo "Version: ${version}"
    echo "========================================="
    
    // Hard-coded paths - BAD PRACTICE
    def configFile = "deployment/${environment}-config.properties"
    
    script {
        // Platform-specific deployment logic
        if (isUnix()) {
            sh """
                echo "Loading configuration from ${configFile}"
                if [ -f ${configFile} ]; then
                    cat ${configFile}
                fi
                
                echo "Deploying rule-engine to ${environment}..."
                # In real world, this would be kubectl apply or docker-compose
                echo "docker run -d --name rule-engine-${environment} \
                    -e ENV=${environment} \
                    -e VERSION=${version} \
                    registry.internal.bank.com/rule-engine:${version}"
                
                echo "Deploying model-service to ${environment}..."
                echo "docker run -d --name model-service-${environment} \
                    -e ENV=${environment} \
                    -e VERSION=${version} \
                    registry.internal.bank.com/model-service:${version}"
                
                # Magic sleep with no explanation
                sleep 10
                
                echo "Deployment to ${environment} complete!"
            """
        } else {
            bat """
                echo Loading configuration from ${configFile}
                if exist ${configFile} type ${configFile}
                
                echo Deploying rule-engine to ${environment}...
                echo docker run -d --name rule-engine-${environment} -e ENV=${environment} -e VERSION=${version} registry.internal.bank.com/rule-engine:${version}
                
                echo Deploying model-service to ${environment}...
                echo docker run -d --name model-service-${environment} -e ENV=${environment} -e VERSION=${version} registry.internal.bank.com/model-service:${version}
                
                timeout /t 10
                
                echo Deployment to ${environment} complete!
            """
        }
    }
    
    // No error handling - can fail silently
    return true
}
