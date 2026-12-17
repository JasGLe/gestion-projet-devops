pipeline {
    agent any

    parameters {
        choice(name: 'DEPLOY_TARGET', choices: ['kubernetes', 'compose'],
               description: 'kubernetes = deploiement sur Minikube ; compose = docker compose + Prometheus/Grafana')
        booleanParam(name: 'SONAR', defaultValue: true,
                     description: 'Lancer analyse SonarQube + Quality Gate (decocher si Sonar est arrete pour economiser la RAM)')
    }

    environment {
        NG_CLI_ANALYTICS = 'false'
        DOCKERHUB_USER   = 'jasserr'
        BACKEND_IMAGE    = "${DOCKERHUB_USER}/gestion-projet-backend"
        FRONTEND_IMAGE   = "${DOCKERHUB_USER}/gestion-projet-frontend"
    }

    stages {
        stage('GIT') {
            steps {
                git branch: 'main',
                    changelog: false,
                    credentialsId: 'jenkins-github-https-cred',
                    url: 'https://github.com/JasGLe/gestion-projet-devops.git'
            }
        }

        stage('BACKEND - Build & Tests') {
            steps {
                dir('backend') {
                    // compile + tests (H2) + rapport JaCoCo (target/site/jacoco/jacoco.xml)
                    sh 'mvn -B clean package'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('SONARQUBE') {
            when { expression { params.SONAR } }
            steps {
                dir('backend') {
                    withSonarQubeEnv('sonarqube') {
                        sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar -Dsonar.projectKey=gestion-projet -Dsonar.projectName=GestionDeProjet -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml'
                    }
                }
            }
        }

        stage('Quality Gate Check') {
            when { expression { params.SONAR } }
            steps {
                timeout(time: 3, unit: 'MINUTES') {
                    script {
                        def qg = waitForQualityGate()
                        if (qg.status != 'OK') {
                            echo "Le Quality Gate a échoué : ${qg.status}"
                            currentBuild.result = 'UNSTABLE'
                        } else {
                            echo "Félicitations ! Quality Gate validé : ${qg.status}"
                        }
                    }
                }
            }
        }

        stage('FRONTEND - Install') {
            steps {
                dir('frontend') {
                    sh 'npm ci --no-audit --no-fund'
                }
            }
        }

        stage('FRONTEND - Tests') {
            steps {
                dir('frontend') {
                    sh 'npx ng test --watch=false'
                }
            }
        }

        stage('FRONTEND - Build') {
            steps {
                dir('frontend') {
                    sh 'npx ng build'
                }
            }
        }

        stage('DOCKER - Build images') {
            steps {
                sh 'docker build -t $BACKEND_IMAGE:$BUILD_NUMBER -t $BACKEND_IMAGE:latest backend'
                sh 'docker build -t $FRONTEND_IMAGE:$BUILD_NUMBER -t $FRONTEND_IMAGE:latest frontend'
            }
        }

        stage('DOCKERHUB - Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-cred',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_TOKEN')]) {
                    sh 'echo $DH_TOKEN | docker login -u $DH_USER --password-stdin'
                    sh 'docker push $BACKEND_IMAGE:$BUILD_NUMBER'
                    sh 'docker push $BACKEND_IMAGE:latest'
                    sh 'docker push $FRONTEND_IMAGE:$BUILD_NUMBER'
                    sh 'docker push $FRONTEND_IMAGE:latest'
                }
            }
        }

        stage('DEPLOY - docker compose') {
            when { expression { params.DEPLOY_TARGET == 'compose' } }
            steps {
                // Livraison continue : on recupere les dernieres images et on (re)demarre l'application
                sh 'docker compose -p gestion-projet pull'
                sh 'docker compose -p gestion-projet up -d'
                sh 'docker compose -p gestion-projet ps'
            }
        }

        stage('MONITORING - Prometheus & Grafana') {
            when { expression { params.DEPLOY_TARGET == 'compose' } }
            steps {
                // demarre (ou met a jour) Prometheus + Grafana ; sans effet s'ils tournent deja
                sh 'docker compose -f monitoring/docker-compose.yml -p monitoring up -d'
                sh 'docker restart prometheus'   // recharge prometheus.yml s'il a change
            }
        }

        stage('DEPLOY - Kubernetes') {
            when { expression { params.DEPLOY_TARGET == 'kubernetes' } }
            steps {
                sh 'kubectl apply -f k8s/namespace.yaml'
                sh 'kubectl apply -f k8s/'
                // force le telechargement des nouvelles images :latest (imagePullPolicy: Always)
                sh 'kubectl -n devops rollout restart deployment/backend deployment/frontend'
                sh 'kubectl -n devops rollout status deployment/backend --timeout=300s'
                sh 'kubectl -n devops rollout status deployment/frontend --timeout=120s'
                sh 'kubectl -n devops get pods,svc'
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
        success {
            archiveArtifacts artifacts: 'backend/target/*.jar, frontend/dist/**', fingerprint: true
        }
    }
}
