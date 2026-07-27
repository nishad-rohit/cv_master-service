
pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Build Docker Image') {
            steps {
                script {
                    // Build the Docker image
                    sh "docker build -t canivora-master-server:latest -f Dockerfile ."
                }
            }
        }
        stage('Run Docker Image') {
            steps {
                script {
                    // Stop and remove any existing container if it exists
                    def containerExists = sh(script: "docker ps -a --filter 'name=canivora-master-server-container' -q", returnStdout: true).trim()
                    if (containerExists) {
                        sh "docker stop canivora-master-server-container || true"
                        sh "docker rm canivora-master-server-container || true"
                    }

                    // Run the Docker container with specified network and environment variables
                    sh """
                    docker run -d \
                        -p 8081:8081 \
                        -e SPRING_CONFIG_IMPORT=optional:configserver:http://40.172.74.112:8086 \
                        -e SPRING_DATASOURCE_URL=jdbc:postgresql://40.172.74.112:5432/canivoradb?currentSchema=cv_master_service \
                        -e SPRING_DATASOURCE_USERNAME=canivora \
                        -e SPRING_DATASOURCE_PASSWORD=Canivora@2024 \
                        -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://40.172.74.112:8761/eureka/ \
                        -e SPRING_ZIPKIN_BASE-URL=http://40.172.74.112:9411 \
                        -e REDIS_HOST=40.172.74.112 \
                        --network canivora-network \
                        --name canivora-master-server-container \
                          canivora-master-server:latest
                    """
                }
            }
        }
    }

    post {
        always {
            // Check container logs
            script {
                def containerRunning = sh(script: "docker inspect -f '{{.State.Running}}' canivora-master-server-container || true", returnStdout: true).trim()
                if (containerRunning == 'true') {
                    sh "docker logs canivora-master-server-container"
                } else {
                    echo "Container canivora-master-server-container is not running."
                }
            }
        }

        cleanup {
            // Clean up Docker containers if not running
            script {
                def containerRunning = sh(script: "docker inspect -f '{{.State.Running}}' canivora-master-server-container || true", returnStdout: true).trim()
                if (containerRunning != 'true') {
                    sh "docker rm -f canivora-master-server-container || true"
                }
            }

            // Clean up Docker images
            script {
                sh 'docker image prune -f --filter "label!=keep=true"'
            }
        }

        success {
            echo 'Pipeline completed successfully. Application is running.'
        }

        failure {
            echo 'Pipeline failed.'
            // Send notification or alert here if needed
        }
    }
}
