pipeline {

    agent {
        label 'employee-agent'
    }

    parameters {
        booleanParam(
            name: 'DEPLOY',
            defaultValue: true,
            description: 'Deploy application to ECS?'
        )
    }

    stages {

        stage('Checkout Source') {
            steps {
                checkout scm
            }
        }

        stage('Branch Information') {
            steps {
                echo "======================================"
                echo "Branch Name : ${env.BRANCH_NAME}"
                echo "Build Number: ${env.BUILD_NUMBER}"
                echo "======================================"
            }
        }

        stage('Build Spring Boot') {
            steps {
                sh '''
                    chmod +x gradlew
                    export GRADLE_OPTS="-Xms128m -Xmx256m"
                    ./gradlew clean build -x test --no-daemon
                '''
            }
        }

        stage('Build Docker Image') {

            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY }
                }
            }

            steps {
                sh '''
                    docker build -t employee-service:${BUILD_NUMBER} .
                '''
            }
        }

        stage('Login to Amazon ECR') {

            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY }
                }
            }

            environment {
                AWS_REGION = 'ap-south-1'
                AWS_ACCOUNT_ID = '188217590021'
            }

            steps {
                sh '''
                    aws ecr get-login-password --region $AWS_REGION | \
                    docker login \
                    --username AWS \
                    --password-stdin $AWS_ACCOUNT_ID.dkr.ecr.$AWS_REGION.amazonaws.com
                '''
            }
        }

        stage('Tag Docker Image') {

            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY }
                }
            }

            environment {
                AWS_REGION = 'ap-south-1'
                AWS_ACCOUNT_ID = '188217590021'
                ECR_REPOSITORY = 'employee-service'
            }

            steps {
                sh '''
                    docker tag employee-service:${BUILD_NUMBER} \
                    ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPOSITORY}:latest
                '''
            }
        }

        stage('Push Docker Image') {

            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY }
                }
            }

            environment {
                AWS_REGION = 'ap-south-1'
                AWS_ACCOUNT_ID = '188217590021'
                ECR_REPOSITORY = 'employee-service'
            }

            steps {
                sh '''
                    docker push ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPOSITORY}:latest
                '''
            }
        }

        stage('Update ECS Service') {

            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY }
                }
            }

            environment {
                AWS_REGION = 'ap-south-1'
                ECS_CLUSTER = 'employee-cluster'
                ECS_SERVICE = 'employee-service-task-service-qskaepe9'
            }

            steps {
                sh '''
                    echo "Starting new deployment..."

                    aws ecs update-service \
                        --cluster $ECS_CLUSTER \
                        --service $ECS_SERVICE \
                        --force-new-deployment \
                        --region $AWS_REGION
                '''
            }
        }

        stage('Wait for ECS Stability') {

            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY }
                }
            }

            environment {
                AWS_REGION = 'ap-south-1'
                ECS_CLUSTER = 'employee-cluster'
                ECS_SERVICE = 'employee-service-task-service-qskaepe9'
            }

            steps {
                sh '''
                echo "======================================"
                echo "Waiting for ECS Deployment..."
                echo "======================================"

                ATTEMPTS=40

                while [ $ATTEMPTS -gt 0 ]
                do
                    STATUS=$(aws ecs describe-services \
                        --cluster $ECS_CLUSTER \
                        --services $ECS_SERVICE \
                        --region $AWS_REGION \
                        --query "services[0].deployments[?status=='PRIMARY'].rolloutState" \
                        --output text)

                    echo "Current Rollout State : $STATUS"

                    if [ "$STATUS" = "COMPLETED" ]; then
                        echo "Deployment completed successfully."
                        exit 0
                    fi

                    echo "Waiting 15 seconds..."
                    sleep 15

                    ATTEMPTS=$((ATTEMPTS-1))
                done

                echo "Deployment did not complete in expected time."
                exit 1
                '''
            }
        }
        
        stage('Cleanup ECR Repository') {

            when {
                allOf {
                    branch 'main'
                    expression { params.DEPLOY }
                }
            }

            environment {
                AWS_REGION = 'ap-south-1'
                ECR_REPOSITORY = 'employee-service'
            }

            steps {
                sh '''
                    echo "======================================"
                    echo "Cleaning old ECR Images"
                    echo "======================================"

                    aws ecr describe-images \
                        --repository-name $ECR_REPOSITORY \
                        --region $AWS_REGION \
                        --query 'sort_by(imageDetails,&imagePushedAt)[].imageDigest' \
                        --output text | tr '\\t' '\\n' > digests.txt

                    TOTAL=$(wc -l < digests.txt)

                    echo "Total Images : $TOTAL"

                    if [ "$TOTAL" -le 1 ]; then
                        echo "Only one image exists. Nothing to delete."
                        exit 0
                    fi

                    DELETE_COUNT=$((TOTAL-1))

                    head -n $DELETE_COUNT digests.txt | while read DIGEST
                    do
                        echo "Deleting Image : $DIGEST"

                        aws ecr batch-delete-image \
                            --repository-name $ECR_REPOSITORY \
                            --region $AWS_REGION \
                            --image-ids imageDigest=$DIGEST
                    done

                    echo "Repository Cleanup Completed."
                '''
            }
        }

        stage('Cleanup') {
            steps {
                sh '''
                    docker image rm -f employee-service:${BUILD_NUMBER} || true

                    docker image prune -af
                '''
            }
        }
    }

    post {

        success {
            echo "Build completed successfully."
        }

        failure {
            echo "Build failed."
        }

        always {
            cleanWs()
        }
    }
}