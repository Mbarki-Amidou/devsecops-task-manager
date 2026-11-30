pipeline {
    agent any

    options {
        skipDefaultCheckout()
        timestamps()
        timeout(time: 90, unit: 'MINUTES')
    }

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-21-openjdk-amd64'
        // Use Jenkins' writable Docker configuration directory for authentication and Buildx.
        DOCKER_CONFIG = '/var/jenkins_home/.docker'
        IMAGE = 'ahmedmbarki/task-manager'
        // Published by the local task-manager container. Reachable from other Docker Desktop containers.
        APP_URL = 'http://host.docker.internal:8081'
        // Existing Jenkins username/password credential for Docker Hub user ahmedmbarki.
        DOCKERHUB_CREDENTIALS = '9b3f185c-5d40-4989-a7d6-93efcda0da77'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B clean package -DskipTests'
            }
        }

        stage('Unit Tests') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        if [ -n "${SONAR_AUTH_TOKEN:-}" ] && [ -z "${SONAR_TOKEN:-}" ]; then
                            export SONAR_TOKEN="$SONAR_AUTH_TOKEN"
                        fi
                        mvn -B sonar:sonar -Dsonar.projectKey=task-manager -Dsonar.qualitygate.wait=true
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                // sonar.qualitygate.wait in the previous stage fails the build when the gate fails.
                // waitForQualityGate needs a SonarQube webhook. The stored token cannot create one.
                echo 'Quality gate is enforced by the Sonar scanner. Create a Sonar webhook before using waitForQualityGate.'
            }
        }

        stage('Dependency Check') {
            steps {
                sh 'mvn -B org.owasp:dependency-check-maven:12.1.0:check -DnvdValidForHours=48'
            }
            post {
                always {
                    archiveArtifacts artifacts: 'target/dependency-check-report.html,target/dependency-check-report.json', allowEmptyArchive: true
                }
            }
        }

        stage('Docker Build') {
            steps {
                sh 'DOCKER_CONFIG=/var/jenkins_home/.docker /usr/libexec/docker/cli-plugins/docker-buildx build --load -t "$IMAGE:$BUILD_NUMBER" -t "$IMAGE:latest" .'
            }
        }

        stage('Trivy Scan') {
            steps {
                sh '''
                    mkdir -p reports
                    docker run --rm \
                        -v /var/run/docker.sock:/var/run/docker.sock \
                        aquasec/trivy:latest image \
                        --exit-code 1 \
                        --severity HIGH,CRITICAL \
                        --format json \
                        "$IMAGE:$BUILD_NUMBER" > reports/trivy-report.json
                '''
            }
        }

        stage('Docker Hub Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: '9b3f185c-5d40-4989-a7d6-93efcda0da77',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {
                    sh '''
                        echo "$DOCKER_PASSWORD" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push "$IMAGE:$BUILD_NUMBER"
                        docker push "$IMAGE:latest"
                        docker logout
                    '''
                }
            }
        }

        stage('Kubernetes Deployment') {
            steps {
                sh '''
                    export KUBECONFIG=/var/jenkins_home/.kube/config
                    kubectl set image deployment/task-manager task-manager="$IMAGE:$BUILD_NUMBER"
                    kubectl rollout status deployment/task-manager --timeout=180s
                '''
            }
        }

        stage('OWASP ZAP') {
            steps {
                sh '''
                    mkdir -p reports
                    docker run --rm \
                        -v infrastructure_jenkins_home:/var/jenkins_home \
                        -w "$WORKSPACE" \
                        ghcr.io/zaproxy/zaproxy:stable \
                        zap-baseline.py -t "$APP_URL" \
                        -r reports/zap-report.html \
                        -J reports/zap-report.json \
                        -I
                '''
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'reports/**/*,target/dependency-check-report.html,target/dependency-check-report.json,target/surefire-reports/*.xml', allowEmptyArchive: true
        }
    }
}
