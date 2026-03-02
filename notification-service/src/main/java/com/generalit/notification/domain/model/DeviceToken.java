package com.generalit.notification.domain.model;

import java.time.Instant;
import java.util.UUID;

public class DeviceToken {

    private UUID id;
    private String userId;
    private String token;
    private Platform platform;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;

    public DeviceToken() {
    }

    private DeviceToken(Builder builder) {
        this.id = builder.id;
        this.userId = builder.userId;
        this.token = builder.token;
        this.platform = builder.platform;
        this.active = builder.active;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public UUID getId() { return id; }
    public String getUserId() { return userId; }
    public String getToken() { return token; }
    public Platform getPlatform() { return platform; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void deactivate() {
        this.active = false;
        this.updatedAt = Instant.now();
    }

    public static class Builder {
        private UUID id;
        private String userId;
        private String token;
        private Platform platform;
        private boolean active = true;
        private Instant createdAt = Instant.now();
        private Instant updatedAt = Instant.now();

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder userId(String userId) { this.userId = userId; return this; }
        public Builder token(String token) { this.token = token; return this; }
        public Builder platform(Platform platform) { this.platform = platform; return this; }
        public Builder active(boolean active) { this.active = active; return this; }
        public Builder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(Instant updatedAt) { this.updatedAt = updatedAt; return this; }

        public DeviceToken build() {
            return new DeviceToken(this);
        }
    }
}
