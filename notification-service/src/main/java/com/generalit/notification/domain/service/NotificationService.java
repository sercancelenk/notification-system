package com.generalit.notification.domain.service;

import com.generalit.notification.domain.model.*;
import com.generalit.notification.domain.port.in.QueryNotificationUseCase;
import com.generalit.notification.domain.port.in.SendNotificationUseCase;
import com.generalit.notification.domain.port.out.DeviceTokenRepository;
import com.generalit.notification.domain.port.out.NotificationRepository;
import com.generalit.notification.domain.port.out.NotificationSender;
import com.generalit.notification.exception.NotificationNotFoundException;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationService implements SendNotificationUseCase, QueryNotificationUseCase {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final NotificationChannelRouter channelRouter;
    private final MeterRegistry meterRegistry;

    public NotificationService(NotificationRepository notificationRepository,
                               DeviceTokenRepository deviceTokenRepository,
                               NotificationChannelRouter channelRouter,
                               MeterRegistry meterRegistry) {
        this.notificationRepository = notificationRepository;
        this.deviceTokenRepository = deviceTokenRepository;
        this.channelRouter = channelRouter;
        this.meterRegistry = meterRegistry;
    }

    @Override
    @Transactional
    public Notification send(NotificationRequest request) {
        Notification notification = Notification.builder()
                .channel(request.channel())
                .recipientId(request.recipientId())
                .title(request.title())
                .body(request.body())
                .imageUrl(request.imageUrl())
                .sound(request.sound())
                .deepLink(request.deepLink())
                .data(request.data())
                .build();

        notification = notificationRepository.save(notification);

        notification.markAsSending();
        notification = notificationRepository.save(notification);

        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            NotificationSender sender = channelRouter.route(request.channel());
            List<DeviceToken> targets = resolveTargets(request);
            NotificationResult result = sender.send(notification, targets);

            if (result.success()) {
                notification.markAsSent();
                incrementCounter(request.channel().name(), "sent");
                log.info("Notification sent successfully: id={}, channel={}, messageId={}",
                        notification.getId(), request.channel(), result.messageId());
            } else {
                notification.markAsFailed(result.errorMessage());
                incrementCounter(request.channel().name(), "failed");
                log.warn("Notification failed: id={}, channel={}, error={}",
                        notification.getId(), request.channel(), result.errorMessage());
            }
        } catch (Exception e) {
            notification.markAsFailed(e.getMessage());
            incrementCounter(request.channel().name(), "failed");
            log.error("Notification error: id={}, channel={}", notification.getId(), request.channel(), e);
        } finally {
            sample.stop(Timer.builder("notification.send.duration")
                    .tag("channel", request.channel().name())
                    .register(meterRegistry));
        }

        return notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public Notification findById(UUID id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Notification> findByRecipientId(String recipientId, Pageable pageable) {
        return notificationRepository.findByRecipientId(recipientId, pageable);
    }

    private List<DeviceToken> resolveTargets(NotificationRequest request) {
        if (request.channel() == NotificationChannel.PUSH) {
            List<DeviceToken> tokens = deviceTokenRepository.findActiveByUserId(request.recipientId());
            if (tokens.isEmpty()) {
                throw new IllegalStateException(
                        "No active device tokens found for user: " + request.recipientId());
            }
            return tokens;
        }
        return List.of();
    }

    private void incrementCounter(String channel, String status) {
        Counter.builder("notification.send.total")
                .tag("channel", channel)
                .tag("status", status)
                .register(meterRegistry)
                .increment();
    }
}
