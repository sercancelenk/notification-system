package com.generalit.notification.adapter.out.persistence.adapter;

import com.generalit.notification.adapter.out.persistence.entity.NotificationEntity;
import com.generalit.notification.adapter.out.persistence.repository.JpaNotificationRepository;
import com.generalit.notification.domain.model.Notification;
import com.generalit.notification.domain.model.NotificationChannel;
import com.generalit.notification.domain.model.NotificationStatus;
import com.generalit.notification.domain.port.out.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class NotificationPersistenceAdapter implements NotificationRepository {

    private final JpaNotificationRepository jpaRepository;

    public NotificationPersistenceAdapter(JpaNotificationRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Notification save(Notification notification) {
        NotificationEntity entity = toEntity(notification);
        NotificationEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Notification> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Page<Notification> findByRecipientId(String recipientId, Pageable pageable) {
        return jpaRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId, pageable)
                .map(this::toDomain);
    }

    private NotificationEntity toEntity(Notification domain) {
        NotificationEntity entity = new NotificationEntity();
        entity.setId(domain.getId());
        entity.setChannel(domain.getChannel().name());
        entity.setRecipientId(domain.getRecipientId());
        entity.setTitle(domain.getTitle());
        entity.setBody(domain.getBody());
        entity.setImageUrl(domain.getImageUrl());
        entity.setSound(domain.getSound());
        entity.setDeepLink(domain.getDeepLink());
        entity.setData(domain.getData());
        entity.setStatus(domain.getStatus().name());
        entity.setErrorMessage(domain.getErrorMessage());
        entity.setRetryCount(domain.getRetryCount());
        entity.setScheduledAt(domain.getScheduledAt());
        entity.setSentAt(domain.getSentAt());
        entity.setDeliveredAt(domain.getDeliveredAt());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        entity.setVersion(domain.getVersion());
        return entity;
    }

    private Notification toDomain(NotificationEntity entity) {
        return Notification.builder()
                .id(entity.getId())
                .channel(NotificationChannel.valueOf(entity.getChannel()))
                .recipientId(entity.getRecipientId())
                .title(entity.getTitle())
                .body(entity.getBody())
                .imageUrl(entity.getImageUrl())
                .sound(entity.getSound())
                .deepLink(entity.getDeepLink())
                .data(entity.getData())
                .status(NotificationStatus.valueOf(entity.getStatus()))
                .errorMessage(entity.getErrorMessage())
                .retryCount(entity.getRetryCount())
                .scheduledAt(entity.getScheduledAt())
                .sentAt(entity.getSentAt())
                .deliveredAt(entity.getDeliveredAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .version(entity.getVersion())
                .build();
    }
}
