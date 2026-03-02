package com.generalit.notification.adapter.in.web.mapper;

import com.generalit.notification.adapter.in.web.dto.DeviceTokenResponseDto;
import com.generalit.notification.adapter.in.web.dto.NotificationResponseDto;
import com.generalit.notification.adapter.in.web.dto.SendNotificationRequestDto;
import com.generalit.notification.domain.model.DeviceToken;
import com.generalit.notification.domain.model.Notification;
import com.generalit.notification.domain.model.NotificationChannel;
import com.generalit.notification.domain.model.NotificationRequest;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationRequest toDomain(SendNotificationRequestDto dto) {
        return new NotificationRequest(
                NotificationChannel.valueOf(dto.channel().toUpperCase()),
                dto.recipientId(),
                dto.title(),
                dto.body(),
                dto.imageUrl(),
                dto.sound(),
                dto.deepLink(),
                dto.data()
        );
    }

    public NotificationResponseDto toDto(Notification notification) {
        return new NotificationResponseDto(
                notification.getId(),
                notification.getChannel().name(),
                notification.getRecipientId(),
                notification.getTitle(),
                notification.getBody(),
                notification.getImageUrl(),
                notification.getSound(),
                notification.getDeepLink(),
                notification.getData(),
                notification.getStatus().name(),
                notification.getErrorMessage(),
                notification.getRetryCount(),
                notification.getSentAt(),
                notification.getDeliveredAt(),
                notification.getCreatedAt()
        );
    }

    public DeviceTokenResponseDto toDto(DeviceToken deviceToken) {
        return new DeviceTokenResponseDto(
                deviceToken.getId(),
                deviceToken.getUserId(),
                deviceToken.getToken(),
                deviceToken.getPlatform().name(),
                deviceToken.isActive(),
                deviceToken.getCreatedAt()
        );
    }
}
