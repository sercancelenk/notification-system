# Notification System — Deployment Guide

Bu doküman, Notification System projesinin (backend + mobil uygulama) production ortamına deploy edilmesi için gerekli adımları içerir. Kubernetes (AWS EKS) odaklıdır.

---

## İçindekiler

1. [Genel Bakış](#1-genel-bakış)
2. [Ön Gereksinimler](#2-ön-gereksinimler)
3. [Backend Deployment (Kubernetes)](#3-backend-deployment-kubernetes)
4. [AWS Altyapı Kurulumu](#4-aws-altyapı-kurulumu)
5. [Mobil Uygulama Build & Dağıtım](#5-mobil-uygulama-build--dağıtım)
6. [CI/CD Önerisi](#6-cicd-önerisi)
7. [Soru & Cevap](#7-soru--cevap)

---

## 1. Genel Bakış

### Proje Yapısı

| Bileşen | Teknoloji | Deploy Hedefi |
|---------|-----------|---------------|
| **notification-service** | Spring Boot 3, Java 21 | Kubernetes (EKS) |
| **PostgreSQL** | PostgreSQL 16 | AWS RDS |

| **notification-test-app** | Kotlin Multiplatform, Compose | Android: Play Store / APK<br>iOS: App Store / TestFlight |

### Mobil Uygulama — Backend URL

Production ortamında mobil uygulama, backend API’ye bağlanır. Backend URL’i:

- **Android:** `composeApp/src/androidMain/.../Platform.kt` → `getBackendBaseUrl()`
- **iOS:** `composeApp/src/iosMain/.../Platform.kt` → `getBackendBaseUrl()`

Production build için bu URL’leri `https://api.yourdomain.com` gibi değere güncellemeniz gerekir.

---

## 2. Ön Gereksinimler

- **AWS CLI** (yapılandırılmış)
- **kubectl**
- **Docker**
- **eksctl** (EKS için)
- **Terraform** (opsiyonel, altyapı için)

---

## 3. Backend Deployment (Kubernetes)

### Adım 3.1: PostgreSQL (RDS)

AWS RDS’de PostgreSQL 16 oluşturun:

```bash
# Örnek: AWS Console veya Terraform
# Engine: PostgreSQL 16
# Instance: db.t3.micro (test) / db.t3.small+ (prod)
# Database: notification_db
# Username: notification_user
# Password: güçlü bir şifre
```

RDS endpoint’i örnek: `notification-db.xxxxx.eu-west-1.rds.amazonaws.com`

### Adım 3.2: Veritabanı Secret

```bash
cd deployment/k8s/

# secret-db.yaml.template'dan kopyala
cp secret-db.yaml.template secret-db.yaml

# secret-db.yaml içindeki değerleri doldur:
# DB_HOST: RDS endpoint
# DB_USERNAME, DB_PASSWORD

# Secret oluştur (kubectl ile)
kubectl apply -f secret-db.yaml
```

### Adım 3.3: Firebase Config

Backend, Firebase credential’larını `application.yml` veya environment üzerinden alır. Production için:

**Seçenek A — Mevcut yapı:**  
`application.yml` içindeki `fcm.apps.1.props` değerlerini environment variable ile override edebilirsiniz (Spring Boot `FCM_APPS_1_PROPS_*` formatı).

**Seçenek B — Secret ile:**  
Firebase service account JSON’u bir Secret’a koyup volume olarak mount edin. Uygulama tarafında `SPRING_CONFIG_ADDITIONAL_LOCATION=file:/app/config/` ile bu config’i okutun.

**Örnek Secret:**

```bash
kubectl create secret generic notification-firebase-secret \
  --from-file=application-fcm.yml=./path/to/application-fcm.yml \
  -n notification-system
```

### Adım 3.4: Docker Image Build & ECR Push

```bash
cd deployment/aws/
chmod +x ecr-setup.sh

# AWS Account ID ve Region ile çalıştır
./ecr-setup.sh 123456789012 eu-west-1
```

`deployment/k8s/deployment.yaml` içindeki `YOUR_ECR_REGISTRY` değerini ECR URI ile değiştirin:

```yaml
image: 123456789012.dkr.ecr.eu-west-1.amazonaws.com/notification-service:latest
```

### Adım 3.5: Kubernetes Deployment

```bash
cd deployment/k8s/

# 1. Namespace ve ConfigMap
kubectl apply -f namespace.yaml
kubectl apply -f configmap.yaml

# 2. Secret (zaten oluşturuldu)
kubectl apply -f secret-db.yaml

# 3. Deployment, Service, HPA
kubectl apply -f deployment.yaml
kubectl apply -f service.yaml
kubectl apply -f hpa.yaml

# 4. Ingress (AWS ALB)
# ingress.yaml içindeki certificate-arn ve host'u güncelleyin
kubectl apply -f ingress.yaml
```

### Adım 3.6: Kustomize ile (Opsiyonel)

```bash
# kustomization.yaml içinde images ve resources kısmını güncelleyin
kubectl apply -k deployment/k8s/
```

### Adım 3.7: Doğrulama

```bash
kubectl get pods -n notification-system
kubectl get svc -n notification-system
kubectl logs -f deployment/notification-service -n notification-system
```

Health check: `https://api.yourdomain.com/actuator/health`

---

## 4. AWS Altyapı Kurulumu

### Adım 4.1: EKS Cluster

**eksctl ile:**

```bash
eksctl create cluster -f deployment/aws/eks-cluster.yaml
```

**Terraform ile:**  
`deployment/aws/terraform/main.tf.example` dosyasını referans alarak kendi Terraform modüllerinizi kurabilirsiniz.

### Adım 4.2: AWS Load Balancer Controller

ALB Ingress kullanıyorsanız AWS Load Balancer Controller gerekir:

```bash
# AWS Load Balancer Controller kurulumu
# https://kubernetes-sigs.github.io/aws-load-balancer-controller/

helm repo add eks https://aws.github.io/eks-charts
helm install aws-load-balancer-controller eks/aws-load-balancer-controller \
  -n kube-system \
  --set clusterName=notification-system-cluster
```

### Adım 4.3: DNS

Route 53 veya benzeri bir DNS sağlayıcıda `api.yourdomain.com` için A/CNAME kaydı oluşturun ve ALB’ye yönlendirin.

---

## 5. Mobil Uygulama Build & Dağıtım

### Android

**Release build:**

```bash
cd notification-test-app
./gradlew :composeApp:assembleRelease
```

Çıktı: `composeApp/build/outputs/apk/release/composeApp-release.apk`

**AAB (Play Store):**

```bash
./gradlew :composeApp:bundleRelease
```

Çıktı: `composeApp/build/outputs/bundle/release/composeApp-release.aab`

**Backend URL:**  
`composeApp/src/androidMain/.../Platform.kt` → `getBackendBaseUrl()` değerini production API URL’i ile değiştirin.

### iOS

**Framework build:**

```bash
./gradlew :composeApp:linkReleaseFrameworkIosArm64
```

Ardından Xcode ile projeyi açıp Archive alın. TestFlight veya App Store için dağıtım yapın.

**Backend URL:**  
`composeApp/src/iosMain/.../Platform.kt` → `getBackendBaseUrl()` değerini production API URL’i ile değiştirin.

### Ortam Bazlı URL (Build Variant)

Farklı ortamlar için farklı URL kullanmak isterseniz:

- **Android:** `buildTypes` + `buildConfigField` veya `BuildConfig`
- **iOS:** `#if DEBUG` / `#if RELEASE` veya xcconfig / scheme

---

## 6. CI/CD Önerisi

### GitHub Actions Örneği

```yaml
# .github/workflows/deploy.yml
name: Deploy

on:
  push:
    branches: [main]

jobs:
  build-and-deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Configure AWS
        uses: aws-actions/configure-aws-credentials@v4
        with:
          aws-access-key-id: ${{ secrets.AWS_ACCESS_KEY_ID }}
          aws-secret-access-key: ${{ secrets.AWS_SECRET_ACCESS_KEY }}
          aws-region: eu-west-1

      - name: Login to ECR
        run: |
          aws ecr get-login-password | docker login --username AWS --password-stdin $ECR_REGISTRY

      - name: Build and push
        run: |
          docker build -t $ECR_REGISTRY/notification-service:$GITHUB_SHA -f notification-service/Dockerfile notification-service/
          docker push $ECR_REGISTRY/notification-service:$GITHUB_SHA

      - name: Deploy to EKS
        run: |
          aws eks update-kubeconfig --name notification-system-cluster
          kubectl set image deployment/notification-service notification-service=$ECR_REGISTRY/notification-service:$GITHUB_SHA -n notification-system
          kubectl rollout status deployment/notification-service -n notification-system
```

---

## 7. Soru & Cevap

### Proje deploy edilebilir mi?

Evet. Backend ve mobil uygulama production ortamına deploy edilebilir. Bu doküman ve `deployment/` klasöründeki dosyalar bu süreç için gerekli adımları içerir.

### Firebase credential’lar production’da nasıl yönetilir?

- Kubernetes Secret
- AWS Secrets Manager
- HashiCorp Vault

gibi bir secret yönetim sistemi kullanın. `application.yml` içinde credential tutmayın.

### Mobil uygulama backend URL’i nasıl değiştirilir?

`Platform.kt` dosyalarında `getBackendBaseUrl()` fonksiyonunu güncelleyin. Build variant veya environment bazlı yapılandırma ile farklı ortamlar için farklı URL kullanabilirsiniz.

### RDS yerine PostgreSQL’i Kubernetes’te mi çalıştırmalıyım?

Production için RDS genelde daha uygun (yedekleme, otomatik güncelleme, scaling). Test için in-cluster PostgreSQL kullanılabilir.

---

## Dosya Yapısı

```
deployment/
├── k8s/
│   ├── namespace.yaml
│   ├── configmap.yaml
│   ├── secret-db.yaml.template
│   ├── deployment.yaml
│   ├── service.yaml
│   ├── ingress.yaml
│   ├── hpa.yaml
│   └── kustomization.yaml
└── aws/
    ├── ecr-setup.sh
    ├── eks-cluster.yaml
    └── terraform/
        └── main.tf.example
```

**Not:** `DEPLOYMENT.md` proje kökündedir (`/DEPLOYMENT.md`).
