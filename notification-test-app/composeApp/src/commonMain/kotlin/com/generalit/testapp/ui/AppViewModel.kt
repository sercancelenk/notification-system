package com.generalit.testapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.generalit.testapp.data.NotificationApi
import com.generalit.testapp.data.NotificationItem
import com.generalit.testapp.platform.getBackendBaseUrl
import com.generalit.testapp.platform.getPlatformName
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.messaging.messaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel : ViewModel() {

    private val api = NotificationApi(getBackendBaseUrl())

    private val _fcmToken = MutableStateFlow("")
    val fcmToken: StateFlow<String> = _fcmToken.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _statusMessage = MutableStateFlow("Fetching FCM token...")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private var isRegistered = false

    init {
        fetchFcmToken()
    }

    private fun fetchFcmToken() {
        viewModelScope.launch {
            var lastError: Exception? = null
            repeat(5) { attempt ->
                try {
                    if (attempt > 0) delay(1500L * attempt)
                    val token = Firebase.messaging.getToken()
                    updateToken(token)
                    return@launch
                } catch (e: Exception) {
                    lastError = e
                    _statusMessage.value = "Token attempt ${attempt + 1}/5: ${e.message}"
                }
            }
            _statusMessage.value = "Token failed: ${lastError?.message}"
        }
    }

    fun updateToken(token: String) {
        _fcmToken.value = token
        _statusMessage.value = "Token received, registering..."
        if (!isRegistered) {
            registerWithBackend(token)
        }
    }

    fun addNotification(item: NotificationItem) {
        _notifications.update { current -> listOf(item) + current }
    }

    fun updateStatus(message: String) {
        _statusMessage.value = message
    }

    private fun registerWithBackend(token: String) {
        viewModelScope.launch {
            val result = api.registerDevice(
                userId = "test-user-1",
                token = token,
                platform = getPlatformName()
            )
            result.onSuccess {
                isRegistered = true
                _statusMessage.value = "Registered with backend (user: test-user-1)"
            }.onFailure { e ->
                _statusMessage.value = "Registration failed: ${e.message}\n(Is backend running?)"
            }
        }
    }
}
