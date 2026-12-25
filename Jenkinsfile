pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 10, unit: 'MINUTES')
    }

    environment {
        APP_BASE_URL = 'http://localhost:8089'
        APP_LOG_PATH = 'app.log'
        MAVEN_OPTS = '-Djavax.net.ssl.trustStoreType=Windows-ROOT'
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
                        bat '''
                            set "PATH=C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.18.8-hotspot\\bin;C:\\Users\\ytmen\\AppData\\Local\\Programs\\apache-maven-3.9.9\\bin;%PATH%"
                            set "JAVA_HOME=C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.18.8-hotspot"
                            mvn -B test jacoco:report -Dtest="*ServiceTest,*PolicyTest,AiGeneratedGapTest"
                        '''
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
                        bat '''
                            set "PATH=C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.18.8-hotspot\\bin;C:\\Users\\ytmen\\AppData\\Local\\Programs\\apache-maven-3.9.9\\bin;%PATH%"
                            set "JAVA_HOME=C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.18.8-hotspot"
                            mvn -B test -Dtest="*ControllerTest,*IntegrationTest,LibraGuardApplicationTests"
                        '''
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
                        bat '''
                            set "PATH=C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.18.8-hotspot\\bin;C:\\Users\\ytmen\\AppData\\Local\\Programs\\apache-maven-3.9.9\\bin;%PATH%"
                            set "JAVA_HOME=C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.18.8-hotspot"
                            mvn -B test -Dgroups=e2e -Dsurefire.excludedGroups=skip-none
                        '''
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
                          nohup java -jar target/*.jar --server.port=8089 > app.log 2>&1 &
                          APP_PID=$!
                          for i in $(seq 1 30); do
                            curl -sf http://localhost:8089/actuator/health > /dev/null && break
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
                        powershell '''
                          $env:PATH = "C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.18.8-hotspot\\bin;C:\\Users\\ytmen\\AppData\\Local\\Programs\\apache-maven-3.9.9\\bin;C:\\Users\\ytmen\\AppData\\Local\\Programs\\Python\\Python312;$env:PATH"
                          $env:JAVA_HOME = "C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.18.8-hotspot"
                          mvn -B -DskipTests package
                          if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
                          $jar = (Get-Item target\\libraguard-*.jar | Where-Object { $_.Name -notmatch 'original' } | Select-Object -First 1).FullName
                          $proc = Start-Process -FilePath "java" -ArgumentList "-jar", "`"$jar`"", "--server.port=8089" -RedirectStandardOutput "app.log" -RedirectStandardError "app_err.log" -PassThru
                          try {
                            $ready = $false
                            for ($i=0; $i -lt 30; $i++) {
                              try {
                                $r = Invoke-WebRequest -UseBasicParsing "http://localhost:8089/actuator/health" -TimeoutSec 2
                                if ($r.StatusCode -eq 200) { $ready = $true; break }
                              } catch {}
                              Start-Sleep -Seconds 2
                            }
                            if (-not $ready) { exit 1 }
                            python ai-agent/ai_gap_test_agent.py; $e1=$LASTEXITCODE
                            python ai-agent/ai_test_agent.py; $e2=$LASTEXITCODE
                            python ai-agent/ai_security_agent.py; $e3=$LASTEXITCODE
                            python ai-agent/ai_performance_agent.py; $e4=$LASTEXITCODE
                            if (($e1 + $e2 + $e3 + $e4) -ne 0) { exit 1 }
                          } finally {
                            if ($proc -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force }
                          }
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

        stage('6. Deploy (Docker / Health Smoke Test)') {
            steps {
                script {
                    if (isUnix()) {
                        sh '''
                          docker build -t libraguard:${BUILD_NUMBER} -t libraguard:latest .
                          docker run -d --name libraguard-jenkins -p 8089:8080 libraguard:latest
                          for i in $(seq 1 30); do
                            if curl -sf http://localhost:8089/actuator/health | grep -q '"UP"'; then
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
                        powershell '''
                          $env:PATH = "C:\\Program Files\\Docker\\Docker\\resources\\bin;C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.18.8-hotspot\\bin;$env:PATH"
                          docker info *> $null
                          $dockerReady = ($LASTEXITCODE -eq 0)
                          $global:LASTEXITCODE = 0
                          if ($dockerReady) {
                            docker build -t libraguard:latest .
                            if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
                          } else {
                            Write-Host "Docker Desktop kapali; uretilen JAR ile /actuator/health smoke testi calistiriliyor..."
                            $jar = (Get-Item target\\libraguard-*.jar | Where-Object { $_.Name -notmatch 'original' } | Select-Object -First 1).FullName
                            $proc = Start-Process -FilePath "java" -ArgumentList "-jar", "`"$jar`"", "--server.port=8090" -RedirectStandardOutput "smoke.log" -RedirectStandardError "smoke_err.log" -PassThru
                            try {
                              $ok = $false
                              for ($i=0; $i -lt 30; $i++) {
                                try {
                                  $resp = Invoke-RestMethod -Uri "http://localhost:8090/actuator/health" -TimeoutSec 2
                                  if ($resp.status -eq "UP") { $ok = $true; break }
                                } catch {}
                                Start-Sleep -Seconds 2
                              }
                              if (-not $ok) {
                                if (Test-Path "smoke.log") { Get-Content "smoke.log" -Tail 30 }
                                if (Test-Path "smoke_err.log") { Get-Content "smoke_err.log" -Tail 30 }
                                exit 1
                              }
                              Write-Host "Deploy smoke test PASSED: /actuator/health -> UP"
                            } finally {
                              if ($proc -and -not $proc.HasExited) { Stop-Process -Id $proc.Id -Force }
                            }
                          }
                          exit 0
                        '''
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
            echo 'Tüm kalite kapıları geçti ve deploy smoke testi başarılı.'
        }
    }
}
