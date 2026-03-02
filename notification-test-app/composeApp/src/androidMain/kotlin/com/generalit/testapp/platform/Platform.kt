package com.generalit.testapp.platform

actual fun getPlatformName(): String = "ANDROID"

// Android emulator: 10.0.2.2 maps to host machine's localhost
actual fun getBackendBaseUrl(): String = "http://10.0.2.2:8080"
