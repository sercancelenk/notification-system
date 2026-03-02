package com.generalit.notification.domain.model;

import java.util.Map;

public record NotificationRequest(
        NotificationChannel channel,
        String recipientId,
        String title,
        String body,
        String imageUrl,
        String sound,
        String deepLink,
        Map<String, String> data
) {
}
