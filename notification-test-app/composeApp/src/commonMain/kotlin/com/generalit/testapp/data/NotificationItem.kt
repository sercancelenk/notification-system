package com.generalit.testapp.data

data class NotificationItem(
    val title: String,
    val body: String,
    val imageUrl: String? = null,
    val sound: String? = null,
    val deepLink: String? = null,
    val receivedAt: String
)
