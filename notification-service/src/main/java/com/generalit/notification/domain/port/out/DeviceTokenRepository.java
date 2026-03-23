package com.generalit.notification.domain.port.out;

import com.generalit.notification.domain.model.DeviceToken;

import java.util.List;
import java.util.Optional;

public interface DeviceTokenRepository {

    DeviceToken save(DeviceToken deviceToken);

    Optional<DeviceToken> findByToken(String token);

    List<DeviceToken> findActiveByUserId(String userId);

    void deleteByToken(String token);
}
