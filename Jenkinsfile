pipeline {
    agent { label 'queue_flow' }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
    }

    triggers {
        pollSCM('H/5 * * * *')
    }

    stages {
        stage('Kodu al') {
            steps {
                checkout scm
                sh 'java -version && mvn -version && google-chrome --version && docker version'
                script {
                    env.QF_KEY = sh(script: 'printf %s "$BUILD_TAG" | sha256sum | cut -c1-16', returnStdout: true).trim()
                    env.QF_IMAGE = 'queueflow-ci:' + env.QF_KEY
                }

            }
        }
        stage('Derleme ve birim testleri') {
            steps {
                sh 'mvn -B -ntp clean package'
            }
        }
        stage('PostgreSQL ortamı') {
            steps {
                script {
                    env.QF_NETWORK = sh(script: 'docker network create "queueflow-$QF_KEY"', returnStdout: true).trim()
                    env.QF_PG = sh(script: '''
                        docker run -d --network "$QF_NETWORK" --network-alias postgres \
                          -p 127.0.0.1::5432 -e POSTGRES_DB=kuyrukakisi \
                          -e POSTGRES_USER=kuyrukakisi -e POSTGRES_PASSWORD=kuyrukakisi postgres:17-alpine
                    ''', returnStdout: true).trim()
                    sh 'docker network connect "$QF_NETWORK" queueflow-agent'
                    env.DB_URL = 'jdbc:postgresql://postgres:5432/kuyrukakisi'
                    env.DB_USERNAME = 'kuyrukakisi'
                    env.DB_PASSWORD = 'kuyrukakisi'
                }
                sh '''
                    for i in $(seq 1 60); do
                        if docker exec "$QF_PG" pg_isready -U kuyrukakisi -d kuyrukakisi; then exit 0; fi
                        sleep 2
                    done
                    exit 1
                '''
            }
        }
        stage('Entegrasyon testleri') {
            steps {
                sh 'mvn -B -ntp "-Dtest=*IT" test'
            }
        }
        stage('Selenium E2E') {
            steps {
                sh 'mvn -B -ntp "-Dtest=*E2E" -Dqf.chrome.noSandbox=true test'
            }
        }
        stage('JaCoCo kapsama raporu') {
            steps {
                sh 'mvn -B -ntp jacoco:report'
                script { env.QF_JACOCO_REPORT = 'true' }
            }
        }
        stage('Yapay zekâ test ajanı') {
            steps {
                script {
                    env.QF_OLLAMA = sh(script: 'docker run -d --network "$QF_NETWORK" --network-alias ollama ollama/ollama:0.5.7', returnStdout: true).trim()
                    env.OLLAMA_URL = 'http://ollama:11434'
                    env.OLLAMA_MODEL = 'qwen2.5:0.5b'
                    env.REQUIRE_LLM = 'true'
                }
                sh '''
                    hazir=false
                    for i in $(seq 1 60); do
                        if curl -fsS "$OLLAMA_URL/api/tags" >/dev/null 2>&1; then hazir=true; break; fi
                        sleep 2
                    done
                    if [ "$hazir" != true ]; then docker logs "$QF_OLLAMA"; exit 1; fi
                    docker exec "$QF_OLLAMA" ollama pull "$OLLAMA_MODEL"
                    echo "Ollama modeli belleğe yükleniyor."
                    curl -fsS --max-time 600 "$OLLAMA_URL/api/generate" \
                      -H 'Content-Type: application/json' \
                      -d "$(printf '{"model":"%s","stream":false,"keep_alive":"10m","prompt":"Reply OK","options":{"num_predict":8}}' "$OLLAMA_MODEL")" \
                      >/dev/null || { docker logs "$QF_OLLAMA"; exit 1; }
                    java -cp target/classes com.queueflow.agent.TestAjani target/ai-report.md || {
                        echo "=== Ollama son log satırları ==="
                        docker logs --tail 40 "$QF_OLLAMA"
                        echo "=== AI raporu ==="
                        if [ -f target/ai-report.md ]; then cat target/ai-report.md; fi
                        exit 1
                    }
                '''
            }
        }
        stage('Kapsama eşiği ve paket doğrulama') {
            steps {
                sh 'mvn -B -ntp -Pfull-coverage -DskipTests verify'
            }
        }
        stage('Docker paketleme ve test dağıtımı') {
            when {
                expression {
                    env.BRANCH_NAME == 'main' || env.GIT_BRANCH == 'origin/main' || env.GIT_BRANCH == 'main'
                }
            }
            steps {
                sh 'docker build -t "$QF_IMAGE" .'
                script {
                    env.QF_IMAGE_BUILT = 'true'
                    env.QF_APP = sh(script: '''
                        docker run -d --network "$QF_NETWORK" --network-alias queueflow-app \
                          -e DB_URL=jdbc:postgresql://postgres:5432/kuyrukakisi \
                          -e DB_USERNAME=kuyrukakisi -e DB_PASSWORD=kuyrukakisi "$QF_IMAGE"
                    ''', returnStdout: true).trim()
                    env.QF_APP_URL = 'http://queueflow-app:8080'
                }
                sh '''
                    for i in $(seq 1 60); do
                        if curl -fsSL "$QF_APP_URL/business-calendar" | grep -q QueueFlow; then exit 0; fi
                        sleep 3
                    done
                    docker logs "$QF_APP"
                    exit 1
                '''
            }
        }
    }

    post {
        always {
            script {
                if (fileExists('target/jacoco.exec') && env.QF_JACOCO_REPORT != 'true') {
                    def sonuc = sh(script: 'mvn -B -ntp jacoco:report', returnStatus: true)
                    if (sonuc != 0) { echo 'JaCoCo raporu oluşturulamadı.' }
                }
                if (env.QF_APP) { sh 'docker rm -f "$QF_APP" || true' }
                if (env.QF_OLLAMA) { sh 'docker rm -f "$QF_OLLAMA" || true' }
                if (env.QF_PG) { sh 'docker rm -f "$QF_PG" || true' }
                if (env.QF_NETWORK) {
                    sh 'docker network disconnect "$QF_NETWORK" queueflow-agent || true'
                    sh 'docker network rm "$QF_NETWORK" || true'
                }
                if (env.QF_IMAGE_BUILT == 'true') { sh 'docker image rm "$QF_IMAGE" || true' }
            }
            junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: 'target/queueflow-0.0.1-SNAPSHOT.jar,target/ai-report.md,target/e2e-hata.png,target/surefire-reports/**,target/site/jacoco/**,target/jacoco.exec'
        }
    }
}
