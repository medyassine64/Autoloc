pipeline {
    agent any

    options {
        disableConcurrentBuilds()
        timeout(time: 60, unit: 'MINUTES')
    }

    environment {
        BACKEND_IMAGE  = 'yassine29091/yassinejouini-backend'
        FRONTEND_IMAGE = 'yassine29091/yassinejouini-frontend'
        IMAGE_TAG      = 'latest'
        COMPOSE_PROJECT_NAME = 'autoloc'
    }

    stages {
        stage('Checkout') {
            steps {
                git branch: 'main',
                    credentialsId: 'github',
                    url: 'https://github.com/medyassine64/Autoloc.git'
            }
        }

        stage('Tests et JaCoCo') {
            steps {
                sh 'chmod +x mvnw'
                sh './mvnw -B clean verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'sonar-token',
                                                  usernameVariable: 'SONAR_USER',
                                                  passwordVariable: 'SONAR_TOKEN')]) {
                    sh './mvnw -B org.sonarsource.scanner.maven:sonar-maven-plugin:3.11.0.3922:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.login=$SONAR_TOKEN -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml -Dsonar.qualitygate.wait=true'
                }
            }
        }

        stage('Build Image') {
            steps {
                sh "docker build -t ${BACKEND_IMAGE}:${IMAGE_TAG} ."
                sh "docker build -t ${FRONTEND_IMAGE}:${IMAGE_TAG} ./frontend"
            }
        }

        stage('Push DockerHub') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub',
                                                  usernameVariable: 'DOCKER_USER',
                                                  passwordVariable: 'DOCKER_PASS')]) {
                    sh 'echo $DOCKER_PASS | docker login -u $DOCKER_USER --password-stdin'
                    sh "docker push ${BACKEND_IMAGE}:${IMAGE_TAG}"
                    sh "docker push ${FRONTEND_IMAGE}:${IMAGE_TAG}"
                }
            }
        }

        stage('Docker Compose') {
            steps {
                withCredentials([file(credentialsId: 'autoloc-env', variable: 'ENV_FILE')]) {
                    sh 'docker compose --env-file "$ENV_FILE" down'
                    sh 'docker compose --env-file "$ENV_FILE" up -d'
                }
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
        success {
            echo 'Pipeline termine avec succes'
        }
        failure {
            echo 'Pipeline en echec : voir les logs du stage rouge'
        }
    }
}
