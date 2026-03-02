package com.generalit.notification.adapter.in.web.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record NotificationResponseDto(
        UUID id,
        String channel,
        String recipientId,
        String title,
        String body,
        String imageUrl,
        String sound,
        String deepLink,
        Map<String, String> data,
        String status,
        String errorMessage,
        int retryCount,
        Instant sentAt,
        Instant deliveredAt,
        Instant createdAt
) {
}
