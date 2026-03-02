package com.generalit.notification.domain.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class Notification {

    private UUID id;
    private NotificationChannel channel;
    private String recipientId;
    private String title;
    private String body;
    private String imageUrl;
    private String sound;
    private String deepLink;
    private Map<String, String> data;
    private NotificationStatus status;
    private String errorMessage;
    private int retryCount;
    private Instant scheduledAt;
    private Instant sentAt;
    private Instant deliveredAt;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;

    public Notification() {
    }

    private Notification(Builder builder) {
        this.id = builder.id;
        this.channel = builder.channel;
        this.recipientId = builder.recipientId;
        this.title = builder.title;
        this.body = builder.body;
        this.imageUrl = builder.imageUrl;
        this.sound = builder.sound;
        this.deepLink = builder.deepLink;
        this.data = builder.data;
        this.status = builder.status;
        this.errorMessage = builder.errorMessage;
        this.retryCount = builder.retryCount;
        this.scheduledAt = builder.scheduledAt;
        this.sentAt = builder.sentAt;
        this.deliveredAt = builder.deliveredAt;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.version = builder.version;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() { return id; }
    public NotificationChannel getChannel() { return channel; }
    public String getRecipientId() { return recipientId; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public String getImageUrl() { return imageUrl; }
    public String getSound() { return sound; }
    public String getDeepLink() { return deepLink; }
    public Map<String, String> getData() { return data; }
    public NotificationStatus getStatus() { return status; }
    public String getErrorMessage() { return errorMessage; }
    public int getRetryCount() { return retryCount; }
    public Instant getScheduledAt() { return scheduledAt; }
    public Instant getSentAt() { return sentAt; }
    public Instant getDeliveredAt() { return deliveredAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }

    public void markAsSending() {
        this.status = NotificationStatus.SENDING;
        this.updatedAt = Instant.now();
    }

    public void markAsSent() {
        this.status = NotificationStatus.SENT;
        this.sentAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void markAsFailed(String errorMessage) {
        this.status = NotificationStatus.FAILED;
        this.errorMessage = errorMessage;
        this.retryCount++;
        this.updatedAt = Instant.now();
    }

    public void markAsDelivered() {
        this.status = NotificationStatus.DELIVERED;
        this.deliveredAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public static class Builder {
        private UUID id;
        private NotificationChannel channel;
        private String recipientId;
        private String title;
        private String body;
        private String imageUrl;
        private String sound;
        private String deepLink;
        private Map<String, String> data;
        private NotificationStatus status = NotificationStatus.PENDING;
        private String errorMessage;
        private int retryCount = 0;
        private Instant scheduledAt;
        private Instant sentAt;
        private Instant deliveredAt;
        private Instant createdAt = Instant.now();
        private Instant updatedAt = Instant.now();
        private Long version;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder channel(NotificationChannel channel) { this.channel = channel; return this; }
        public Builder recipientId(String recipientId) { this.recipientId = recipientId; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder body(String body) { this.body = body; return this; }
        public Builder imageUrl(String imageUrl) { this.imageUrl = imageUrl; return this; }
        public Builder sound(String sound) { this.sound = sound; return this; }
        public Builder deepLink(String deepLink) { this.deepLink = deepLink; return this; }
        public Builder data(Map<String, String> data) { this.data = data; return this; }
        public Builder status(NotificationStatus status) { this.status = status; return this; }
        public Builder errorMessage(String errorMessage) { this.errorMessage = errorMessage; return this; }
        public Builder retryCount(int retryCount) { this.retryCount = retryCount; return this; }
        public Builder scheduledAt(Instant scheduledAt) { this.scheduledAt = scheduledAt; return this; }
        public Builder sentAt(Instant sentAt) { this.sentAt = sentAt; return this; }
        public Builder deliveredAt(Instant deliveredAt) { this.deliveredAt = deliveredAt; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(Instant updatedAt) { this.updatedAt = updatedAt; return this; }
        public Builder version(Long version) { this.version = version; return this; }

        public Notification build() {
            return new Notification(this);
        }
    }
}
