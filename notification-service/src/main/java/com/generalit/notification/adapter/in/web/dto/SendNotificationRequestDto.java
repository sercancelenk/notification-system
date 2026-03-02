package com.generalit.notification.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

@Schema(description = "Request to send a notification")
public record SendNotificationRequestDto(

        @NotNull(message = "Channel is required")
        @Schema(description = "Notification channel", example = "PUSH", allowableValues = {"PUSH", "SMS", "EMAIL"})
        String channel,

        @NotBlank(message = "Recipient ID is required")
        @Schema(description = "Target user identifier", example = "user-123")
        String recipientId,

        @Schema(description = "Notification title", example = "Hello!")
        String title,

        @NotBlank(message = "Body is required")
        @Schema(description = "Notification body text", example = "You have a new message")
        String body,

        @Schema(description = "Image URL to display in the notification", example = "https://picsum.photos/512/256")
        String imageUrl,

        @Schema(description = "Notification sound (use 'default' for system sound)", example = "default")
        String sound,

        @Schema(description = "Deep link URL to open when notification is tapped", example = "myapp://orders/123")
        String deepLink,

        @Schema(description = "Additional key-value data payload")
        Map<String, String> data
) {
}
