package com.generalit.notification.domain.service;

import com.generalit.notification.domain.model.DeviceToken;
import com.generalit.notification.domain.model.Platform;
import com.generalit.notification.domain.port.in.RegisterDeviceUseCase;
import com.generalit.notification.domain.port.out.DeviceTokenRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class DeviceService implements RegisterDeviceUseCase {

    private static final Logger log = LoggerFactory.getLogger(DeviceService.class);

    private final DeviceTokenRepository deviceTokenRepository;
    private final MeterRegistry meterRegistry;

    public DeviceService(DeviceTokenRepository deviceTokenRepository,
                         MeterRegistry meterRegistry) {
        this.deviceTokenRepository = deviceTokenRepository;
        this.meterRegistry = meterRegistry;
    }

    @Override
    @Transactional
    public DeviceToken register(String userId, String token, Platform platform) {
        Optional<DeviceToken> existing = deviceTokenRepository.findByToken(token);
        if (existing.isPresent()) {
            log.info("Device token already registered: userId={}, platform={}", userId, platform);
            return existing.get();
        }

        DeviceToken deviceToken = DeviceToken.builder()
                .userId(userId)
                .token(token)
                .platform(platform)
                .build();

        DeviceToken saved = deviceTokenRepository.save(deviceToken);
        meterRegistry.gauge("notification.active.device.tokens",
                deviceTokenRepository.findActiveByUserId(userId).size());
        log.info("Device registered: userId={}, platform={}", userId, platform);
        return saved;
    }

    @Override
    @Transactional
    public void unregister(String token) {
        deviceTokenRepository.deleteByToken(token);
        log.info("Device unregistered: token={}", token);
    }
}
