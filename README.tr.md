# Notification System

Push, SMS ve Email bildirim servisi + Kotlin Multiplatform mobil test uygulaması.

**FCM (Firebase Cloud Messaging)** ile Android ve iOS desteklenir. Android'de push tam çalışır; iOS'ta simulator'da token alınır, gerçek cihazda push için APNs key gerekir.

---

## İçindekiler

- [Proje Yapısı](#proje-yapisi)
- [Backend Çalıştırma](#backend-calistirma)
- [Deployment](#deployment)
- [Mobil Uygulama - Android](#mobil-uygulama-android)
- [Mobil Uygulama - iOS](#mobil-uygulama-ios)
- [Backend API Dokümantasyonu](#backend-api-dokumantasyonu)
- [Konfigürasyon](#konfigurasyon)

---

<a id="proje-yapisi"></a>
## Proje Yapısı

```
notification-system/
├── notification-service/      # Spring Boot backend (Java 21)
├── notification-test-app/     # Kotlin Multiplatform mobil uygulama
│   ├── composeApp/            # Shared + Android + iOS kod
│   └── iosApp/                # iOS Swift wrapper
├── deployment/                # K8s manifests, AWS configs
├── docker-compose.yml         # PostgreSQL + Prometheus
├── DEPLOYMENT.md              # Production deployment rehberi
└── prometheus.yml             # Prometheus scrape config
```

<a id="deployment"></a>
### Deployment

Production ortamına (Kubernetes, AWS EKS) deploy için **[DEPLOYMENT.md](DEPLOYMENT.md)** dokümanına bakın.

---

<a id="backend-calistirma"></a>
## Backend Çalıştırma

### Adım 1: Gereksinimler

- **Java 21** (SDKMAN, Homebrew veya Oracle JDK)
- **Docker** (PostgreSQL için)
- **Gradle 8.x** (proje wrapper ile gelir)

Java sürümünü kontrol et:
```bash
java -version
# openjdk version "21.x.x" olmalı
```

### Adım 2: Docker Compose ile Çalıştır (Önerilen)

Tüm servisleri (PostgreSQL + Backend + Prometheus) tek komutla başlat:

```bash
cd notification-system
docker-compose up -d
```

İlk build birkaç dakika sürebilir. Başarılı başlangıçta:

```
notification-postgres    Up (healthy)
notification-service    Up
notification-prometheus Up
```

**Sadece PostgreSQL ile yerel çalıştırma:**

```bash
docker-compose up -d postgres
cd notification-service && ./gradlew bootRun
```

### Adım 3: Firebase Credential'ları

Backend Firebase credential'larını `application.yml` üzerinden okur. Bu dosya güvenlik nedeniyle `.gitignore`'da — repo'da yok.

**İlk kurulum:**
```bash
cd notification-service/src/main/resources
cp application.yml.example application.yml
# application.yml içindeki fcm.apps.1.props bölümünü Firebase Console'dan indirdiğin service account JSON ile doldur
```

Production için environment variable veya secret manager kullanın.

### Adım 4: Doğrulama

| Endpoint | URL |
|----------|-----|
| **Swagger UI** | http://localhost:8080/swagger-ui/index.html |
| **Health Check** | http://localhost:8080/actuator/health |
| **Prometheus** | http://localhost:8080/actuator/prometheus |

Health check:
```bash
curl http://localhost:8080/actuator/health | jq
# "status": "UP" olmalı
```

---

<a id="mobil-uygulama-android"></a>
## Mobil Uygulama - Android

### Adım 1: Gereksinimler

- **Android Studio** (Hedgehog / Ladybug veya üzeri)
- **Firebase projesi** (backend ile aynı: `sercandemopush`)

### Adım 2: Firebase Console'da Android Uygulaması Ekle

1. https://console.firebase.google.com adresine git
2. `sercandemopush` projesini seç (veya kendi projen)
3. **Project Settings** (dişli ikonu) → **General** sekmesi
4. **"Add app"** → **Android** ikonuna tıkla
5. Bilgileri gir:
   - **Android package name:** `com.generalit.testapp`
   - **App nickname:** Push Test App (isteğe bağlı)
6. **Register app** butonuna bas
7. **Download `google-services.json`** butonuna tıkla

### Adım 3: google-services.json Dosyasını Yerleştir

İndirdiğin `google-services.json` dosyasını şu konuma kopyala:

```
notification-test-app/composeApp/google-services.json
```

Dizin yapısı:
```
notification-test-app/
└── composeApp/
    ├── google-services.json   ← buraya
    ├── build.gradle.kts
    └── src/
```

### Adım 4: Android Studio'da Aç

1. Android Studio'yu aç
2. **File → Open** → `notification-test-app` klasörünü seç
3. **Open** → Gradle sync'in bitmesini bekle
4. Sorun çıkarsa: **File → Sync Project with Gradle Files**

> Proje `gradlew` ile gelir. Terminal'den: `./gradlew tasks`

### Adım 5: Emulator Seçimi

**Önemli:** Push notification alabilmek için emulator **Google Play Services** desteklemelidir.

1. **Tools → Device Manager**
2. **Create Device** veya mevcut bir cihaz seç
3. System Image: **"Google Play"** veya **"Google APIs"** etiketli bir image seç (örn. API 34, Pixel 7)
4. "Google Play" olmayan "Google APIs" veya "AOSP" image'ları FCM desteklemez

### Adım 6: Uygulamayı Çalıştır

1. **Backend'in çalıştığından emin ol** (localhost:8080)
2. Emulator'ü başlat
3. **Run** (yeşil play) butonuna bas veya `Shift+F10`
4. Uygulama yüklendiğinde:
   - Android 13+ ise **notification izni** isteyecek → **Allow** de
   - FCM token alınacak ve ekranda görünecek
   - Token otomatik olarak backend'e `test-user-1` kullanıcısı olarak kaydedilecek
   - Status: **"Registered with backend (user: test-user-1)"** yazmalı

![Android uygulama ekranı](docs/images/android-screenshot.png)

### Adım 7: Push Test Et

1. Swagger UI'ı aç: http://localhost:8080/swagger-ui/index.html
2. **POST /api/v1/notifications** endpoint'ini aç
3. **Try it out** → Request body:

```json
{
  "channel": "PUSH",
  "recipientId": "test-user-1",
  "title": "Siparişiniz Hazır!",
  "body": "Sipariş #123 teslimata çıktı",
  "imageUrl": "https://picsum.photos/512/256",
  "sound": "default",
  "deepLink": "myapp://orders/123",
  "data": {
    "orderId": "123"
  }
}
```

4. **Execute** → Emulator'de push notification görünecek

### Sorun Giderme (Android)

| Sorun | Çözüm |
|-------|-------|
| "Token fetch failed" | Emulator'de Google Play Services yüklü mü kontrol et |
| "Registration failed" | Backend çalışıyor mu? `curl http://localhost:8080/actuator/health` |
| Push gelmiyor | `recipientId` = `test-user-1` olmalı (uygulama bu ID ile kayıt oluyor) |
| google-services.json hatası | Dosya `composeApp/` içinde mi? Package name `com.generalit.testapp` ile eşleşiyor mu? |

---

<a id="mobil-uygulama-ios"></a>
## Mobil Uygulama - iOS

### FCM ile iOS — APNs Opsiyonel

Uygulama **FCM (Firebase Cloud Messaging)** kullanır. iOS'ta:

- **Simulator:** FCM token alınabilir, backend'e kayıt yapılabilir. Push bildirimi **çalışmaz** (Apple kısıtlaması).
- **Gerçek cihaz:** Push almak için **APNs key** Firebase'e yüklenmeli. APNs olmadan da uygulama çalışır, sadece push gelmez.

### Adım 1: Gereksinimler

- **Mac** + **Xcode** (güncel sürüm)
- **XcodeGen** — `brew install xcodegen` (Xcode projesi oluşturmak için)
- **CocoaPods** — `sudo gem install cocoapods` veya `brew install cocoapods`
- **iOS Simulator runtime** — Xcode → Settings → Platforms → iOS indir
- **Apple Developer hesabı** — Sadece gerçek cihazda push için gerekli

### Adım 2: Firebase Console'da iOS Uygulaması Ekle

1. https://console.firebase.google.com → `sercandemopush` projesi
2. **Project Settings** → **Add app** → **iOS**
3. **Bundle ID:** `com.byzas.pushdemo` (proje bu ID'yi kullanıyor)
4. **Download `GoogleService-Info.plist`**

### Adım 3: GoogleService-Info.plist Yerleştir

İndirdiğin dosyayı şu konuma kopyala:

```
notification-test-app/composeApp/src/iosMain/resources/GoogleService-Info.plist
```

### Adım 4: Xcode Projesi Oluştur ve Çalıştır

Proje **XcodeGen** ile oluşturulur. Manuel Xcode projesi oluşturmaya gerek yok.

#### 4a. Tek Komutla (Önerilen)

```bash
cd notification-test-app/iosApp
chmod +x setup-and-open.sh
./setup-and-open.sh
```

Bu script:
1. ComposeApp framework'ü build eder (~2–3 dk)
2. XcodeGen ile `iosApp.xcodeproj` oluşturur
3. Xcode'u açar

#### 4b. Manuel Adımlar

```bash
# 1. Framework build
cd notification-test-app
./gradlew :composeApp:linkReleaseFrameworkIosArm64

# 2. Xcode projesi oluştur
cd iosApp
xcodegen generate

# 3. Xcode aç
open iosApp.xcodeproj
```

### Adım 5: Xcode'da İlk Çalıştırma

1. **Team seç:** Sol panel → **iosApp** target → **Signing & Capabilities** → **Team** dropdown'dan Apple hesabını seç (yoksa "Add Account" ile ekle)
2. **Cihaz seç:** Üstteki cihaz menüsünden **iPhone 15** (veya başka simulator) veya bağlı gerçek iPhone
3. **Çalıştır:** **Run** (▶) veya `⌘R`
4. Uygulama açıldığında:
   - Bildirim izni isteyecek → **Allow**
   - FCM token alınacak ve ekranda görünecek
   - Token backend'e `test-user-1` olarak kaydedilecek
   - Status: **"Registered with backend (user: test-user-1)"** yazmalı

> **Backend çalışıyor olmalı.** Önce `docker-compose up -d` veya `./gradlew bootRun` ile backend'i başlat.

### Adım 6: Gerçek Cihazda Backend URL

Simulator `localhost` kullanır. **Gerçek iPhone** kullanıyorsan backend'e erişemez — Mac IP gerekir:

1. Mac'te **System Settings → Network** veya terminal: `ipconfig getifaddr en0`
2. `composeApp/src/iosMain/kotlin/.../Platform.kt` dosyasında `getBackendBaseUrl()` fonksiyonunu düzenle:

```kotlin
// Gerçek cihaz için:
return "http://192.168.1.XXX:8080"  // Mac IP'nizi yazın
```

3. Framework'ü yeniden build edin: `./gradlew :composeApp:linkReleaseFrameworkIosArm64`
4. Xcode'da tekrar Run

### Adım 7: APNs (Sadece Gerçek Cihazda Push İçin)

Push bildirimi almak istiyorsan:

1. developer.apple.com → **Keys** → APNs key oluştur, `.p8` indir
2. Firebase Console → **Project Settings** → **Cloud Messaging** → APNs key yükle
3. Xcode projesinde **Push Notifications** ve **Background Modes → Remote notifications** zaten `iosApp.entitlements` ile ekli

APNs olmadan uygulama çalışır; sadece gerçek cihazda push gelmez.

### Adım 8: Push Test Et (Swagger)

1. Swagger UI: http://localhost:8080/swagger-ui/index.html
2. **POST /api/v1/notifications** → **Try it out**
3. Request body (recipientId = `test-user-1`):

```json
{
  "channel": "PUSH",
  "recipientId": "test-user-1",
  "title": "iOS Test",
  "body": "Push bildirimi testi",
  "imageUrl": "https://picsum.photos/512/256",
  "sound": "default"
}
```

4. **Execute** — Simulator'de push gelmez; gerçek cihazda (APNs ile) gelir.

### iOS Dosya Yapısı

```
notification-test-app/iosApp/
├── project.yml              # XcodeGen konfigürasyonu
├── setup-and-open.sh        # Tek komutla kurulum
├── iosApp/                  # Swift kaynakları
│   ├── iOSApp.swift
│   ├── AppDelegate.swift
│   ├── Info.plist
│   └── iosApp.entitlements  # Push Notifications
└── iosApp.xcodeproj         # (xcodegen generate ile oluşur)
```

### Sorun Giderme (iOS)

| Sorun | Çözüm |
|-------|-------|
| XcodeGen bulunamıyor | `brew install xcodegen` |
| CocoaPods bulunamıyor | `sudo gem install cocoapods` veya `brew install cocoapods` |
| "generic/platform=iOS" hatası | Xcode → Settings → Platforms → iOS indir |
| Framework bulunamadı | Önce `./gradlew :composeApp:linkReleaseFrameworkIosArm64` çalıştır |
| Simulator'de push gelmiyor | Normal — gerçek cihaz + APNs gerekli |
| Token alınamıyor | GoogleService-Info.plist doğru yerde mi? Bundle ID `com.byzas.pushdemo` |
| Backend'e bağlanamıyor | Gerçek cihazda `Platform.kt` → Mac IP kullan |
| Signing hatası | Xcode → Signing & Capabilities → Team seç |

---

<a id="backend-api-dokumantasyonu"></a>
## Backend API Dokümantasyonu

**Base URL:** `http://localhost:8080`  
**Swagger UI:** http://localhost:8080/swagger-ui/index.html

### Devices API (`/api/v1/devices`)

#### Cihaz Token Kaydet

| Method | Endpoint | Açıklama |
|--------|----------|----------|
| `POST` | `/api/v1/devices` | FCM token kaydı |

**Request Body:**
```json
{
  "userId": "user-123",
  "token": "fcm-device-token-string",
  "platform": "ANDROID"
}
```

| Alan | Tip | Zorunlu | Açıklama |
|------|-----|---------|----------|
| userId | string | ✓ | Kullanıcı ID |
| token | string | ✓ | FCM device token |
| platform | string | ✓ | `ANDROID` veya `IOS` |

**Response (201):**
```json
{
  "id": "uuid",
  "userId": "user-123",
  "token": "fcm-token...",
  "platform": "ANDROID",
  "active": true,
  "createdAt": "2026-03-02T12:00:00Z"
}
```

#### Cihaz Token Sil

| Method | Endpoint | Açıklama |
|--------|----------|----------|
| `DELETE` | `/api/v1/devices/{token}` | Token kaydını siler |

**Response:** 204 No Content

---

### Notifications API (`/api/v1/notifications`)

#### Bildirim Gönder

| Method | Endpoint | Açıklama |
|--------|----------|----------|
| `POST` | `/api/v1/notifications` | Push/SMS/Email bildirimi gönderir |

**Request Body:**
```json
{
  "channel": "PUSH",
  "recipientId": "user-123",
  "title": "Başlık",
  "body": "Mesaj içeriği",
  "imageUrl": "https://example.com/image.png",
  "sound": "default",
  "deepLink": "myapp://orders/123",
  "data": {
    "orderId": "123"
  }
}
```

| Alan | Tip | Zorunlu | Açıklama |
|------|-----|---------|----------|
| channel | string | ✓ | `PUSH`, `SMS`, `EMAIL` |
| recipientId | string | ✓ | Hedef kullanıcı ID |
| title | string | | Bildirim başlığı |
| body | string | ✓ | Bildirim metni |
| imageUrl | string | | Rich push için görsel URL |
| sound | string | | Ses: `default` = sistem sesi. Özel ses için [aşağıya](#özel-bildirim-sesi) bakın. |
| deepLink | string | | Tıklanınca açılacak URL |
| data | object | | Ek key-value verisi |

**Response (201):**
```json
{
  "id": "uuid",
  "channel": "PUSH",
  "recipientId": "user-123",
  "title": "Başlık",
  "body": "Mesaj içeriği",
  "imageUrl": "https://...",
  "sound": "default",
  "deepLink": "myapp://orders/123",
  "data": {"orderId": "123"},
  "status": "SENT",
  "errorMessage": null,
  "retryCount": 0,
  "sentAt": "2026-03-02T12:00:00Z",
  "deliveredAt": null,
  "createdAt": "2026-03-02T12:00:00Z"
}
```

#### Bildirim ID ile Sorgula

| Method | Endpoint | Açıklama |
|--------|----------|----------|
| `GET` | `/api/v1/notifications/{id}` | Tek bildirim getirir |

**Response (200):** NotificationResponseDto

#### Kullanıcıya Göre Bildirimleri Listele

| Method | Endpoint | Açıklama |
|--------|----------|----------|
| `GET` | `/api/v1/notifications?recipientId=...&page=...&size=...` | Sayfalı liste |

| Parametre | Tip | Varsayılan | Açıklama |
|-----------|-----|------------|----------|
| recipientId | string | — | Zorunlu |
| page | int | 0 | Sayfa numarası |
| size | int | 20 | Sayfa boyutu |

**Response (200):** Spring Page<NotificationResponseDto>

---

### Özel Bildirim Sesi

`default` yerine kendi ses dosyanızı kullanmak için:

**Android:**
1. Ses dosyasını (`.mp3`, `.wav` veya `.ogg`, max ~1MB) şu klasöre koyun:
   ```
   composeApp/src/androidMain/res/raw/
   ```
2. Dosya adı küçük harf, tire/alt çizgi ile (örn. `siparis_hazir.mp3`)
3. API'de `sound` alanına **uzantısız** dosya adını yazın:
   ```json
   "sound": "siparis_hazir"
   ```

**iOS:**
1. Ses dosyasını (`.caf`, `.aiff`, `.wav`; max ~30 sn) Xcode projesine ekleyin
2. API'de `sound` alanına dosya adını yazın:
   ```json
   "sound": "siparis_hazir.caf"
   ```

**Örnek:** `notification_sound.mp3` → Android'de `"sound": "notification_sound"`

---

### Örnek cURL Komutları

```bash
# Device kaydet
curl -X POST http://localhost:8080/api/v1/devices \
  -H "Content-Type: application/json" \
  -d '{"userId":"user-123","token":"fcm-token","platform":"ANDROID"}'

# Bildirim gönder
curl -X POST http://localhost:8080/api/v1/notifications \
  -H "Content-Type: application/json" \
  -d '{"channel":"PUSH","recipientId":"user-123","title":"Merhaba","body":"Test mesajı","imageUrl":"https://picsum.photos/512/256","sound":"default","deepLink":"myapp://test"}'

# Bildirimleri listele
curl "http://localhost:8080/api/v1/notifications?recipientId=user-123&page=0&size=20"
```

---

<a id="konfigurasyon"></a>
## Konfigürasyon

### Backend (application.yml)

| Env Variable | Default | Açıklama |
|--------------|---------|----------|
| `DB_HOST` | localhost | PostgreSQL host |
| `DB_PORT` | 5432 | PostgreSQL port |
| `DB_NAME` | notification_db | Veritabanı adı |
| `DB_USERNAME` | notification_user | DB kullanıcı |
| `DB_PASSWORD` | notification_pass | DB şifre |

### Mobil Uygulama

| Platform | Backend URL | Dosya |
|----------|-------------|-------|
| Android emulator | `http://10.0.2.2:8080` | `Platform.kt` (androidMain) |
| iOS simulator | `http://localhost:8080` | `Platform.kt` (iosMain) |
| Gerçek cihaz | Mac IP veya ngrok | `Platform.kt` → `getBackendBaseUrl()` |

---

## Mimari

- **Backend:** Hexagonal Architecture, Spring Boot 3, PostgreSQL, FCM
- **Mobil:** Kotlin Multiplatform, Compose Multiplatform, Firebase Messaging
- **Rich Push:** imageUrl, sound, deepLink destekli
