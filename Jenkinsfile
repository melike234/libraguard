pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        APP_BASE_URL = 'http://localhost:8080'
        APP_LOG_PATH = 'app.log'
    }

    stages {
        stage('1. Checkout') {
            steps {
                checkout scm
            }
        }

        stage('2. Unit Tests & JaCoCo') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn -B test jacoco:report -Dtest="*ServiceTest,*PolicyTest,AiGeneratedGapTest"'
                    } else {
                        bat 'mvn -B test jacoco:report -Dtest="*ServiceTest,*PolicyTest,AiGeneratedGapTest"'
                    }
                }
            }
            post {
                always {
                    archiveArtifacts artifacts: 'target/site/jacoco/**', allowEmptyArchive: true
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('3. Integration Tests') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn -B test -Dtest="*ControllerTest,*IntegrationTest,LibraGuardApplicationTests"'
                    } else {
                        bat 'mvn -B test -Dtest="*ControllerTest,*IntegrationTest,LibraGuardApplicationTests"'
                    }
                }
            }
        }

        stage('4. E2E Tests (Selenium Headless Chrome)') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn -B test -Dgroups=e2e -Dsurefire.excludedGroups=skip-none'
                    } else {
                        bat 'mvn -B test -Dgroups=e2e -Dsurefire.excludedGroups=skip-none'
                    }
                }
            }
            post {
                failure {
                    archiveArtifacts artifacts: 'target/e2e-screenshots/**', allowEmptyArchive: true
                }
            }
        }

        stage('5. AI Agent Suite (Gap + Functional + Security + Performance)') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                          mvn -B -DskipTests package
                          nohup java -jar target/*.jar > app.log 2>&1 &
                          APP_PID=$!
                          for i in $(seq 1 30); do
                            curl -sf http://localhost:8080/actuator/health > /dev/null && break
                            sleep 2
                          done
                          pip install -r ai-agent/requirements.txt
                          python3 ai-agent/ai_gap_test_agent.py
                          python3 ai-agent/ai_test_agent.py
                          python3 ai-agent/ai_security_agent.py
                          python3 ai-agent/ai_performance_agent.py
                          kill $APP_PID || true
                        '''
                    } else {
                        bat '''
                          python ai-agent\\ai_gap_test_agent.py
                          python -m py_compile ai-agent\\ai_test_agent.py ai-agent\\ai_security_agent.py ai-agent\\ai_performance_agent.py
                        '''
                    }
                }
            }
            post {
                always {
                    archiveArtifacts artifacts: 'ai-agent/reports/**,src/test/java/com/libraguard/ai/**,app.log', allowEmptyArchive: true
                }
            }
        }

        stage('6. Deploy (Docker Build & Health Smoke Test)') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                          docker build -t libraguard:${BUILD_NUMBER} -t libraguard:latest .
                          docker run -d --name libraguard-jenkins -p 8081:8080 libraguard:latest
                          for i in $(seq 1 30); do
                            if curl -sf http://localhost:8081/actuator/health | grep -q '"UP"'; then
                              docker rm -f libraguard-jenkins
                              exit 0
                            fi
                            sleep 2
                          done
                          docker logs libraguard-jenkins
                          docker rm -f libraguard-jenkins
                          exit 1
                        '''
                    } else {
                        bat 'docker build -t libraguard:latest .'
                    }
                }
            }
        }
    }

    post {
        failure {
            echo 'Pipeline fail-fast kuralı gereği durduruldu. Sonraki aşamalar ve deploy çalıştırılmadı.'
        }
        success {
            echo 'Tüm kalite kapıları geçti ve Docker deploy smoke testi başarılı.'
        }
    }
}
