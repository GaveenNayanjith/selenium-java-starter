// Declarative pipeline for Jenkins.
// Requires: JDK 17 and Maven tool installations named "jdk17" and "maven3" (Manage Jenkins > Tools),
// Google Chrome on the agent, and the Allure Jenkins plugin for the report step.
pipeline {
    agent any

    tools {
        jdk 'jdk17'
        maven 'maven3'
    }

    parameters {
        choice(name: 'SUITE', choices: ['smoke', 'regression'], description: 'TestNG suite to run')
        string(name: 'BASE_URL', defaultValue: '', description: 'Override base URL (blank = config default)')
        choice(name: 'BROWSER', choices: ['chrome', 'firefox', 'edge'], description: 'Browser')
    }

    options {
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
        timestamps()
    }

    triggers {
        cron('H 1 * * *') // nightly
    }

    environment {
        HEADLESS = 'true'
        // For a real app, bind the password from Jenkins credentials instead of config files:
        // TEST_PASSWORD = credentials('app-test-password')
    }

    stages {
        stage('Test') {
            steps {
                // Parameters reach the framework as env vars (BASE_URL, BROWSER), which Config reads
                // directly; this avoids interpolating user input into the shell command.
                withEnv(["BASE_URL=${params.BASE_URL}", "BROWSER=${params.BROWSER}", "SUITE=${params.SUITE}"]) {
                    sh 'mvn -B -ntp clean test -Dsuite="$SUITE"'
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
            allure includeProperties: false, results: [[path: 'target/allure-results']]
            archiveArtifacts artifacts: 'target/screenshots/*.png', allowEmptyArchive: true
        }
    }
}
