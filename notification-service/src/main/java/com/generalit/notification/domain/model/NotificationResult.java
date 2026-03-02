package com.generalit.notification.domain.model;

public record NotificationResult(
        boolean success,
        String messageId,
        String errorMessage
) {

    public static NotificationResult success(String messageId) {
        return new NotificationResult(true, messageId, null);
    }

    public static NotificationResult failure(String errorMessage) {
        return new NotificationResult(false, null, errorMessage);
    }
}
