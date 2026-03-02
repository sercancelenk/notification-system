package com.generalit.testapp

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.core.app.NotificationCompat
import com.generalit.testapp.data.NotificationItem
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PushNotificationService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"] ?: "No Title"
        val body = remoteMessage.notification?.body
            ?: remoteMessage.data["body"] ?: "No Body"
        val imageUrl = remoteMessage.notification?.imageUrl?.toString()
            ?: remoteMessage.data["imageUrl"]
        val deepLink = remoteMessage.data["deepLink"]
        val sound = remoteMessage.data["sound"]

        val timestamp = SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault()).format(Date())

        Log.d("FCM", "Received: title=$title, body=$body, image=$imageUrl, deepLink=$deepLink, sound=$sound")

        val item = NotificationItem(
            title = title,
            body = body,
            imageUrl = imageUrl,
            sound = sound,
            deepLink = deepLink,
            receivedAt = timestamp
        )
        AppViewModelHolder.viewModel?.addNotification(item)

        showNotification(title, body, imageUrl, deepLink, sound)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "New token: $token")
        AppViewModelHolder.viewModel?.updateToken(token)
    }

    private fun showNotification(title: String, body: String, imageUrl: String?, deepLink: String?, sound: String?) {
        val notificationBuilder = NotificationCompat.Builder(this, "push_notifications")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (sound != null && sound != "default") {
            val rawName = sound.substringBeforeLast(".").ifEmpty { sound }
            val soundUri = Uri.parse("android.resource://$packageName/raw/$rawName")
            notificationBuilder.setSound(soundUri)
        }

        if (deepLink != null) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLink)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            notificationBuilder.setContentIntent(pendingIntent)
        }

        if (imageUrl != null) {
            try {
                val bitmap = BitmapFactory.decodeStream(URL(imageUrl).openStream())
                if (bitmap != null) {
                    notificationBuilder
                        .setLargeIcon(bitmap)
                        .setStyle(
                            NotificationCompat.BigPictureStyle()
                                .bigPicture(bitmap)
                                .bigLargeIcon(null as android.graphics.Bitmap?)
                        )
                }
            } catch (e: Exception) {
                Log.w("FCM", "Failed to load notification image", e)
            }
        }

        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }
}
