pipeline {
   agent any
   environment {
       IMAGE_NAME  = "devops-demo-app"
       IMAGE_TAG   = "v${BUILD_NUMBER}"
       GITOPS_REPO = "github.com/pmmonika1414/devops-gitops-manifest.git"
   }
   stages {
       stage('1. Maven Build & Unit Test') {
           steps {
               sh 'mvn -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true clean test package'
           }
       }
       stage('2. Build Container Image') {
           steps {
               sh 'docker build -t ${IMAGE_NAME}:${IMAGE_TAG} .'
           }
       }
       stage('3. Image Vulnerability Scan (Trivy)') {
           steps {
               sh 'docker run --rm -v /var/run/docker.sock:/var/run/docker.sock aquasec/trivy:latest image --severity HIGH,CRITICAL --exit-code 0 ${IMAGE_NAME}:${IMAGE_TAG}'
           }
       }
       stage('4. GitOps Update (Push Tag to Manifest Repo)') {
           steps {
               withCredentials([usernamePassword(credentialsId: 'github-creds', usernameVariable: 'GIT_USER', passwordVariable: 'GIT_PASS')]) {
                   sh '''
                     rm -rf gitops-repo
                     git -c http.sslVerify=false clone https://${GIT_USER}:${GIT_PASS}@${GITOPS_REPO} gitops-repo
                     cd gitops-repo
                     git config user.name "Jenkins CI"
                     git config user.email "jenkins@local"
                     sed -i "s|image: devops-demo-app:.*|image: ${IMAGE_NAME}:${IMAGE_TAG}|g" deployment.yaml
                     git add deployment.yaml
                     git commit -m "GitOps: deploy ${IMAGE_NAME}:${IMAGE_TAG}" || true
                     git -c http.sslVerify=false push origin main
                   '''
               }
           }
       }
       stage('5. REST API Validation') {
           steps {
               sh '''
                 echo "Waiting 25 seconds for ArgoCD to sync deployment to Kubernetes..."
                 sleep 25
                 curl -f http://host.docker.internal:30080/api/health
               '''
           }
       }
   }
}
