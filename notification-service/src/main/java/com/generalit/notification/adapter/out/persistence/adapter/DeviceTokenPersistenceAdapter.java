package com.generalit.notification.adapter.out.persistence.adapter;

import com.generalit.notification.adapter.out.persistence.entity.DeviceTokenEntity;
import com.generalit.notification.adapter.out.persistence.repository.JpaDeviceTokenRepository;
import com.generalit.notification.domain.model.DeviceToken;
import com.generalit.notification.domain.model.Platform;
import com.generalit.notification.domain.port.out.DeviceTokenRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class DeviceTokenPersistenceAdapter implements DeviceTokenRepository {

    private final JpaDeviceTokenRepository jpaRepository;

    public DeviceTokenPersistenceAdapter(JpaDeviceTokenRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public DeviceToken save(DeviceToken deviceToken) {
        DeviceTokenEntity entity = toEntity(deviceToken);
        DeviceTokenEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<DeviceToken> findByToken(String token) {
        return jpaRepository.findByToken(token).map(this::toDomain);
    }

    @Override
    public List<DeviceToken> findActiveByUserId(String userId) {
        return jpaRepository.findByUserIdAndActiveTrue(userId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteByToken(String token) {
        jpaRepository.deleteByToken(token);
    }

    private DeviceTokenEntity toEntity(DeviceToken domain) {
        DeviceTokenEntity entity = new DeviceTokenEntity();
        entity.setId(domain.getId());
        entity.setUserId(domain.getUserId());
        entity.setToken(domain.getToken());
        entity.setPlatform(domain.getPlatform().name());
        entity.setActive(domain.isActive());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }

    private DeviceToken toDomain(DeviceTokenEntity entity) {
        return DeviceToken.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .token(entity.getToken())
                .platform(Platform.valueOf(entity.getPlatform()))
                .active(entity.isActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
