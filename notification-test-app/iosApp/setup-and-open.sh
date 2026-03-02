#!/bin/bash
# iOS projesini oluştur ve Xcode'da aç
# Önce framework build edilir, sonra XcodeGen ile proje oluşturulur

set -e
cd "$(dirname "$0")/.."

echo "1. ComposeApp framework build ediliyor..."
./gradlew :composeApp:linkReleaseFrameworkIosArm64 --no-daemon

echo "2. XcodeGen kurulu mu kontrol ediliyor..."
if ! command -v xcodegen &> /dev/null; then
    echo "XcodeGen bulunamadı. Kurulum: brew install xcodegen"
    exit 1
fi

echo "3. Xcode projesi oluşturuluyor..."
cd iosApp
xcodegen generate

echo "4. Xcode açılıyor..."
open iosApp.xcodeproj

echo "Tamamlandı! Xcode'da:"
echo "  - Team seçin (Signing & Capabilities)"
echo "  - Cihaz/simulator seçip Run (⌘R)"
