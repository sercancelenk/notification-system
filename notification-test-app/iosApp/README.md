# iOS App — Xcode Projesi

Bu klasör XcodeGen ile Xcode projesi oluşturur. Manuel proje oluşturmaya gerek yok.

> **Tam rehber:** Ana [README.md](../../README.md#mobil-uygulama-ios) içindeki iOS bölümünde Firebase kurulumu, APNs, backend URL ve sorun giderme detayları var.

---

## Hızlı Başlangıç

### 1. Ön Koşullar

- **XcodeGen:** `brew install xcodegen`
- **GoogleService-Info.plist:** `composeApp/src/iosMain/resources/` içinde olmalı (Firebase Console'dan indir)
- **Backend çalışıyor olmalı:** `docker-compose up -d` veya `./gradlew bootRun`

### 2. Projeyi Oluştur ve Aç

```bash
cd notification-test-app/iosApp
chmod +x setup-and-open.sh
./setup-and-open.sh
```

Bu script:
1. ComposeApp framework'ü build eder (~2–3 dk)
2. XcodeGen ile `iosApp.xcodeproj` oluşturur
3. Xcode'u açar

### 3. Xcode'da Çalıştır

1. **Team seç:** iosApp target → Signing & Capabilities → Team
2. **Cihaz seç:** Simulator (örn. iPhone 15) veya bağlı iPhone
3. **Run:** ⌘R

---

## Manuel Adımlar

Script kullanmak istemezsen:

```bash
cd notification-test-app
./gradlew :composeApp:linkReleaseFrameworkIosArm64

cd iosApp
xcodegen generate
open iosApp.xcodeproj
```

---

## Gerçek Cihazda Backend URL

Simulator `localhost` kullanır. Gerçek iPhone için `composeApp/src/iosMain/kotlin/.../Platform.kt` içinde `getBackendBaseUrl()` → Mac IP (`http://192.168.x.x:8080`) yazın, sonra framework'ü yeniden build edin.

---

## Dosya Yapısı

```
iosApp/
├── project.yml          # XcodeGen konfigürasyonu
├── setup-and-open.sh    # Tek komutla kurulum
├── iosApp/              # Swift kaynakları
│   ├── iOSApp.swift
│   ├── ContentView.swift
│   ├── AppDelegate.swift
│   ├── Info.plist
│   └── iosApp.entitlements
└── iosApp.xcodeproj     # (xcodegen generate ile oluşur)
```
