#!/bin/bash
# AWS ECR repository oluşturma ve Docker image push
# Kullanım: ./ecr-setup.sh AWS_ACCOUNT_ID AWS_REGION

set -e

AWS_ACCOUNT_ID="${1:?AWS Account ID gerekli}"
AWS_REGION="${2:-eu-west-1}"
ECR_REPO="notification-service"
IMAGE_TAG="${IMAGE_TAG:-latest}"

ECR_URI="${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPO}"

echo "ECR Repository: ${ECR_URI}"

# ECR login
aws ecr get-login-password --region "${AWS_REGION}" | docker login --username AWS --password-stdin "${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"

# Repository yoksa oluştur
aws ecr describe-repositories --repository-names "${ECR_REPO}" --region "${AWS_REGION}" 2>/dev/null || \
  aws ecr create-repository --repository-name "${ECR_REPO}" --region "${AWS_REGION}"

# Build
cd "$(dirname "$0")/../.."
docker build -t "${ECR_REPO}:${IMAGE_TAG}" -f notification-service/Dockerfile notification-service/

# Tag & Push
docker tag "${ECR_REPO}:${IMAGE_TAG}" "${ECR_URI}:${IMAGE_TAG}"
docker push "${ECR_URI}:${IMAGE_TAG}"

echo "Image pushed: ${ECR_URI}:${IMAGE_TAG}"
