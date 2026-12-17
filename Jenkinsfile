pipeline {
    agent any

    environment {
        // Evite la question interactive d'Angular CLI sur les statistiques
        NG_CLI_ANALYTICS = 'false'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Backend - Build & Tests') {
            steps {
                dir('backend') {
                    // compile, lance les tests (H2) et genere le rapport JaCoCo
                    sh 'mvn -B clean package'
                }
            }
            post {
                always {
                    junit 'backend/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Frontend - Install') {
            steps {
                dir('frontend') {
                    sh 'npm ci --no-audit --no-fund'
                }
            }
        }

        stage('Frontend - Tests') {
            steps {
                dir('frontend') {
                    sh 'npx ng test --watch=false'
                }
            }
        }

        stage('Frontend - Build') {
            steps {
                dir('frontend') {
                    sh 'npx ng build'
                }
            }
        }
    }

    post {
        success {
            archiveArtifacts artifacts: 'backend/target/*.jar, frontend/dist/**', fingerprint: true
        }
    }
}
