package com.generalit.notification.adapter.in.web.dto;

import java.time.Instant;
import java.util.UUID;

public record DeviceTokenResponseDto(
        UUID id,
        String userId,
        String token,
        String platform,
        boolean active,
        Instant createdAt
) {
}
