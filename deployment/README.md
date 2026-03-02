# Deployment

Bu klasör, Notification System'in Kubernetes (AWS EKS) üzerinde deploy edilmesi için gerekli dosyaları içerir.

**Ana doküman:** Proje kökündeki [DEPLOYMENT.md](../DEPLOYMENT.md) — tüm adımlar orada açıklanmıştır.

## Hızlı Başlangıç

```bash
# 1. ECR'a image push
./aws/ecr-setup.sh AWS_ACCOUNT_ID eu-west-1

# 2. Secret oluştur
cp k8s/secret-db.yaml.template k8s/secret-db.yaml
# secret-db.yaml düzenle (RDS bilgileri)

# 3. Kubernetes'e deploy
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secret-db.yaml
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
kubectl apply -f k8s/hpa.yaml
```
