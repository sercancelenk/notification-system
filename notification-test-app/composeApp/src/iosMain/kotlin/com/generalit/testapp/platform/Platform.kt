package com.generalit.testapp.platform

actual fun getPlatformName(): String = "IOS"

// iOS: Use Mac's IP when testing on real device, or localhost for simulator
// TODO: Configure for your network - e.g. "http://192.168.1.x:8080"
actual fun getBackendBaseUrl(): String = "http://localhost:8080"
