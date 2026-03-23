package com.generalit.notification.adapter.out.persistence.repository;

import com.generalit.notification.adapter.out.persistence.entity.DeviceTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaDeviceTokenRepository extends JpaRepository<DeviceTokenEntity, UUID> {

    Optional<DeviceTokenEntity> findByToken(String token);

    List<DeviceTokenEntity> findByUserIdAndActiveTrue(String userId);

    void deleteByToken(String token);
}
