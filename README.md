# Notification System

Push, SMS, and Email notification service + Kotlin Multiplatform mobile test app.

**FCM (Firebase Cloud Messaging)** supports both Android and iOS. Push works fully on Android; on iOS, tokens can be obtained in the simulator, but an APNs key is required for push on a real device.

---

## Table of Contents

- [Project Structure](#project-structure)
- [Running the Backend](#running-the-backend)
- [Deployment](#deployment)
- [Mobile App - Android](#mobile-app-android)
- [Mobile App - iOS](#mobile-app-ios)
- [Backend API Documentation](#backend-api-documentation)
- [Configuration](#configuration)

---

<a id="project-structure"></a>
## Project Structure

```
notification-system/
├── notification-service/      # Spring Boot backend (Java 21)
├── notification-test-app/     # Kotlin Multiplatform mobile app
│   ├── composeApp/            # Shared + Android + iOS code
│   └── iosApp/                # iOS Swift wrapper
├── deployment/                # K8s manifests, AWS configs
├── docker-compose.yml         # PostgreSQL
├── DEPLOYMENT.md              # Production deployment guide
```

<a id="deployment"></a>
### Deployment

For deploying to a production environment (Kubernetes, AWS EKS), see **[DEPLOYMENT.md](DEPLOYMENT.md)**.

---

<a id="running-the-backend"></a>
## Running the Backend

### Step 1: Prerequisites

- **Java 21** (SDKMAN, Homebrew, or Oracle JDK)
- **Docker** (for PostgreSQL)
- **Gradle 8.x** (comes with the project wrapper)

Check your Java version:
```bash
java -version
# should be openjdk version "21.x.x"
```

### Step 2: Run with Docker Compose (Recommended)

Start all services (PostgreSQL + Backend) with a single command:

```bash
cd notification-system
docker-compose up -d
```

The first build may take a few minutes. On successful startup:

```
notification-postgres    Up (healthy)
notification-service    Up
```

**Run locally with PostgreSQL only:**

```bash
docker-compose up -d postgres
cd notification-service && ./gradlew bootRun
```

### Step 3: Firebase Credentials

The backend reads Firebase credentials from `application.yml`. This file is excluded from the repo via `.gitignore` for security reasons.

**Initial setup:**
```bash
cd notification-service/src/main/resources
cp application.yml.example application.yml
# Fill in the fcm.apps.1.props section in application.yml
# with the service account JSON downloaded from Firebase Console
```

Use environment variables or a secret manager for production.

### Step 4: Verification

| Endpoint | URL |
|----------|-----|
| **Swagger UI** | http://localhost:8080/swagger-ui/index.html |
| **Health Check** | http://localhost:8080/actuator/health |

Health check:
```bash
curl http://localhost:8080/actuator/health | jq
# "status": "UP" expected
```

---

<a id="mobile-app-android"></a>
## Mobile App - Android

### Step 1: Prerequisites

- **Android Studio** (Hedgehog / Ladybug or later)
- **Firebase project** (same as backend: `sercandemopush`)

### Step 2: Add an Android App in Firebase Console

1. Go to https://console.firebase.google.com
2. Select the `sercandemopush` project (or your own)
3. **Project Settings** (gear icon) → **General** tab
4. Click **"Add app"** → **Android** icon
5. Enter the details:
   - **Android package name:** `com.generalit.testapp`
   - **App nickname:** Push Test App (optional)
6. Click **Register app**
7. Click **Download `google-services.json`**

### Step 3: Place google-services.json

Copy the downloaded `google-services.json` file to:

```
notification-test-app/composeApp/google-services.json
```

Directory structure:
```
notification-test-app/
└── composeApp/
    ├── google-services.json   ← here
    ├── build.gradle.kts
    └── src/
```

### Step 4: Open in Android Studio

1. Open Android Studio
2. **File → Open** → select the `notification-test-app` folder
3. **Open** → wait for Gradle sync to complete
4. If issues arise: **File → Sync Project with Gradle Files**

> The project includes `gradlew`. From terminal: `./gradlew tasks`

### Step 5: Select an Emulator

**Important:** The emulator must support **Google Play Services** to receive push notifications.

1. **Tools → Device Manager**
2. **Create Device** or select an existing one
3. System Image: choose an image labeled **"Google Play"** or **"Google APIs"** (e.g. API 34, Pixel 7)
4. Images without "Google Play" (plain "Google APIs" or "AOSP") do not support FCM

### Step 6: Run the App

1. **Make sure the backend is running** (localhost:8080)
2. Start the emulator
3. Click **Run** (green play) or press `Shift+F10`
4. When the app loads:
   - On Android 13+, it will request **notification permission** → click **Allow**
   - An FCM token will be fetched and displayed on screen
   - The token will be automatically registered with the backend as `test-user-1`
   - Status should read: **"Registered with backend (user: test-user-1)"**

![Android app screen](docs/images/android-screenshot.png)

### Step 7: Test Push

1. Open Swagger UI: http://localhost:8080/swagger-ui/index.html
2. Open the **POST /api/v1/notifications** endpoint
3. **Try it out** → Request body:

```json
{
  "channel": "PUSH",
  "recipientId": "test-user-1",
  "title": "Your Order is Ready!",
  "body": "Order #123 is out for delivery",
  "imageUrl": "https://picsum.photos/512/256",
  "sound": "default",
  "deepLink": "myapp://orders/123",
  "data": {
    "orderId": "123"
  }
}
```

4. **Execute** → a push notification will appear on the emulator

### Troubleshooting (Android)

| Issue | Solution |
|-------|----------|
| "Token fetch failed" | Check that Google Play Services is installed on the emulator |
| "Registration failed" | Is the backend running? `curl http://localhost:8080/actuator/health` |
| No push received | `recipientId` must be `test-user-1` (the app registers with this ID) |
| google-services.json error | Is the file inside `composeApp/`? Does the package name match `com.generalit.testapp`? |

---

<a id="mobile-app-ios"></a>
## Mobile App - iOS

### FCM on iOS — APNs Optional

The app uses **FCM (Firebase Cloud Messaging)**. On iOS:

- **Simulator:** FCM token can be obtained and registered with the backend. Push notifications **do not work** (Apple restriction).
- **Real device:** An **APNs key** must be uploaded to Firebase to receive push. The app works without APNs; pushes just won't arrive.

### Step 1: Prerequisites

- **Mac** + **Xcode** (latest version)
- **XcodeGen** — `brew install xcodegen` (to generate the Xcode project)
- **CocoaPods** — `sudo gem install cocoapods` or `brew install cocoapods`
- **iOS Simulator runtime** — Xcode → Settings → Platforms → download iOS
- **Apple Developer account** — only required for push on a real device

### Step 2: Add an iOS App in Firebase Console

1. https://console.firebase.google.com → `sercandemopush` project
2. **Project Settings** → **Add app** → **iOS**
3. **Bundle ID:** `com.byzas.pushdemo` (used by the project)
4. **Download `GoogleService-Info.plist`**

### Step 3: Place GoogleService-Info.plist

Copy the downloaded file to:

```
notification-test-app/composeApp/src/iosMain/resources/GoogleService-Info.plist
```

### Step 4: Generate the Xcode Project and Run

The project uses **XcodeGen**. No need to create the Xcode project manually.

#### 4a. One Command (Recommended)

```bash
cd notification-test-app/iosApp
chmod +x setup-and-open.sh
./setup-and-open.sh
```

This script:
1. Builds the ComposeApp framework (~2–3 min)
2. Generates `iosApp.xcodeproj` with XcodeGen
3. Opens Xcode

#### 4b. Manual Steps

```bash
# 1. Build the framework
cd notification-test-app
./gradlew :composeApp:linkReleaseFrameworkIosArm64

# 2. Generate Xcode project
cd iosApp
xcodegen generate

# 3. Open Xcode
open iosApp.xcodeproj
```

### Step 5: First Run in Xcode

1. **Select Team:** Left panel → **iosApp** target → **Signing & Capabilities** → choose your Apple account from the **Team** dropdown (add it via "Add Account" if not present)
2. **Select device:** Choose **iPhone 15** (or another simulator) or a connected real iPhone from the device menu
3. **Run:** Click **Run** (▶) or press `⌘R`
4. When the app opens:
   - It will request notification permission → click **Allow**
   - An FCM token will be fetched and shown on screen
   - The token will be registered with the backend as `test-user-1`
   - Status should read: **"Registered with backend (user: test-user-1)"**

> **The backend must be running.** Start it first with `docker-compose up -d` or `./gradlew bootRun`.

### Step 6: Backend URL on a Real Device

The simulator uses `localhost`. A **real iPhone** cannot reach the backend this way — you need the Mac's IP:

1. On Mac: **System Settings → Network** or run: `ipconfig getifaddr en0`
2. Edit the `getBackendBaseUrl()` function in `composeApp/src/iosMain/kotlin/.../Platform.kt`:

```kotlin
// For real device:
return "http://192.168.1.XXX:8080"  // replace with your Mac's IP
```

3. Rebuild the framework: `./gradlew :composeApp:linkReleaseFrameworkIosArm64`
4. Run again in Xcode

### Step 7: APNs (Only for Push on a Real Device)

To receive push notifications:

1. developer.apple.com → **Keys** → create an APNs key, download the `.p8` file
2. Firebase Console → **Project Settings** → **Cloud Messaging** → upload the APNs key
3. **Push Notifications** and **Background Modes → Remote notifications** are already configured in `iosApp.entitlements`

The app works without APNs; pushes simply won't arrive on a real device.

### Step 8: Test Push (Swagger)

1. Swagger UI: http://localhost:8080/swagger-ui/index.html
2. **POST /api/v1/notifications** → **Try it out**
3. Request body (recipientId = `test-user-1`):

```json
{
  "channel": "PUSH",
  "recipientId": "test-user-1",
  "title": "iOS Test",
  "body": "Push notification test",
  "imageUrl": "https://picsum.photos/512/256",
  "sound": "default"
}
```

4. **Execute** — push will not arrive on simulator; it will on a real device (with APNs).

### iOS File Structure

```
notification-test-app/iosApp/
├── project.yml              # XcodeGen configuration
├── setup-and-open.sh        # One-command setup
├── iosApp/                  # Swift sources
│   ├── iOSApp.swift
│   ├── AppDelegate.swift
│   ├── Info.plist
│   └── iosApp.entitlements  # Push Notifications
└── iosApp.xcodeproj         # (generated by xcodegen generate)
```

### Troubleshooting (iOS)

| Issue | Solution |
|-------|----------|
| XcodeGen not found | `brew install xcodegen` |
| CocoaPods not found | `sudo gem install cocoapods` or `brew install cocoapods` |
| "generic/platform=iOS" error | Xcode → Settings → Platforms → download iOS |
| Framework not found | Run `./gradlew :composeApp:linkReleaseFrameworkIosArm64` first |
| No push on simulator | Expected — real device + APNs required |
| Cannot obtain token | Is GoogleService-Info.plist in the right place? Bundle ID: `com.byzas.pushdemo` |
| Cannot connect to backend | On real device, update `Platform.kt` → use Mac IP |
| Signing error | Xcode → Signing & Capabilities → select Team |

---

<a id="backend-api-documentation"></a>
## Backend API Documentation

**Base URL:** `http://localhost:8080`  
**Swagger UI:** http://localhost:8080/swagger-ui/index.html

### Devices API (`/api/v1/devices`)

#### Register Device Token

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/devices` | Register an FCM token |

**Request Body:**
```json
{
  "userId": "user-123",
  "token": "fcm-device-token-string",
  "platform": "ANDROID"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| userId | string | ✓ | User ID |
| token | string | ✓ | FCM device token |
| platform | string | ✓ | `ANDROID` or `IOS` |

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

#### Delete Device Token

| Method | Endpoint | Description |
|--------|----------|-------------|
| `DELETE` | `/api/v1/devices/{token}` | Removes the token registration |

**Response:** 204 No Content

---

### Notifications API (`/api/v1/notifications`)

#### Send a Notification

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/notifications` | Sends a Push/SMS/Email notification |

**Request Body:**
```json
{
  "channel": "PUSH",
  "recipientId": "user-123",
  "title": "Title",
  "body": "Message content",
  "imageUrl": "https://example.com/image.png",
  "sound": "default",
  "deepLink": "myapp://orders/123",
  "data": {
    "orderId": "123"
  }
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| channel | string | ✓ | `PUSH`, `SMS`, `EMAIL` |
| recipientId | string | ✓ | Target user ID |
| title | string | | Notification title |
| body | string | ✓ | Notification text |
| imageUrl | string | | Image URL for rich push |
| sound | string | | Sound: `default` = system sound. See [below](#custom-notification-sound) for custom sounds. |
| deepLink | string | | URL to open on tap |
| data | object | | Additional key-value payload |

**Response (201):**
```json
{
  "id": "uuid",
  "channel": "PUSH",
  "recipientId": "user-123",
  "title": "Title",
  "body": "Message content",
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

#### Get Notification by ID

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/notifications/{id}` | Returns a single notification |

**Response (200):** NotificationResponseDto

#### List Notifications by User

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/notifications?recipientId=...&page=...&size=...` | Paginated list |

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| recipientId | string | — | Required |
| page | int | 0 | Page number |
| size | int | 20 | Page size |

**Response (200):** Spring `Page<NotificationResponseDto>`

---

<a id="custom-notification-sound"></a>
### Custom Notification Sound

To use your own sound file instead of `default`:

**Android:**
1. Place the sound file (`.mp3`, `.wav`, or `.ogg`, max ~1 MB) in:
   ```
   composeApp/src/androidMain/res/raw/
   ```
2. Use lowercase letters with hyphens/underscores (e.g. `order_ready.mp3`)
3. Set the `sound` field in the API to the filename **without extension**:
   ```json
   "sound": "order_ready"
   ```

**iOS:**
1. Add the sound file (`.caf`, `.aiff`, `.wav`; max ~30 s) to the Xcode project
2. Set the `sound` field in the API to the full filename:
   ```json
   "sound": "order_ready.caf"
   ```

**Example:** `notification_sound.mp3` → Android: `"sound": "notification_sound"`

---

### Example cURL Commands

```bash
# Register a device
curl -X POST http://localhost:8080/api/v1/devices \
  -H "Content-Type: application/json" \
  -d '{"userId":"user-123","token":"fcm-token","platform":"ANDROID"}'

# Send a notification
curl -X POST http://localhost:8080/api/v1/notifications \
  -H "Content-Type: application/json" \
  -d '{"channel":"PUSH","recipientId":"user-123","title":"Hello","body":"Test message","imageUrl":"https://picsum.photos/512/256","sound":"default","deepLink":"myapp://test"}'

# List notifications
curl "http://localhost:8080/api/v1/notifications?recipientId=user-123&page=0&size=20"
```

---

<a id="configuration"></a>
## Configuration

### Backend (application.yml)

| Env Variable | Default | Description |
|--------------|---------|-------------|
| `DB_HOST` | localhost | PostgreSQL host |
| `DB_PORT` | 5432 | PostgreSQL port |
| `DB_NAME` | notification_db | Database name |
| `DB_USERNAME` | notification_user | DB user |
| `DB_PASSWORD` | notification_pass | DB password |

### Mobile App

| Platform | Backend URL | File |
|----------|-------------|------|
| Android emulator | `http://10.0.2.2:8080` | `Platform.kt` (androidMain) |
| iOS simulator | `http://localhost:8080` | `Platform.kt` (iosMain) |
| Real device | Mac IP or ngrok | `Platform.kt` → `getBackendBaseUrl()` |

---

## Architecture

- **Backend:** Hexagonal Architecture, Spring Boot 3, PostgreSQL, FCM
- **Mobile:** Kotlin Multiplatform, Compose Multiplatform, Firebase Messaging
- **Rich Push:** imageUrl, sound, and deepLink support
