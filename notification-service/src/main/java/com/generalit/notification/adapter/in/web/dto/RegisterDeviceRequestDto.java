package com.generalit.notification.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request to register a device token for push notifications")
public record RegisterDeviceRequestDto(

        @NotBlank(message = "User ID is required")
        @Schema(description = "User identifier", example = "user-123")
        String userId,

        @NotBlank(message = "Token is required")
        @Schema(description = "FCM device token")
        String token,

        @NotNull(message = "Platform is required")
        @Schema(description = "Device platform", example = "ANDROID", allowableValues = {"ANDROID", "IOS"})
        String platform
) {
}
