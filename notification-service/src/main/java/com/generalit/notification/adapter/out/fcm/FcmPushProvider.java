package com.generalit.notification.adapter.out.fcm;

import com.generalit.notification.domain.model.DeviceToken;
import com.generalit.notification.domain.model.Notification;
import com.generalit.notification.domain.model.NotificationResult;
import com.generalit.notification.domain.port.out.PushProvider;
import com.google.firebase.messaging.*;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class FcmPushProvider implements PushProvider {

    private static final Logger log = LoggerFactory.getLogger(FcmPushProvider.class);

    private final FirebaseMessaging firebaseMessaging;
    private final MeterRegistry meterRegistry;

    public FcmPushProvider(FirebaseMessaging firebaseMessaging,
                           MeterRegistry meterRegistry) {
        this.firebaseMessaging = firebaseMessaging;
        this.meterRegistry = meterRegistry;
    }

    @Override
    public String getProviderName() {
        return "FCM";
    }

    @Override
    public boolean supports(DeviceToken target) {
        return true;
    }

    @Override
    public NotificationResult send(Notification notification, List<DeviceToken> targets) {
        List<String> tokens = targets.stream()
                .map(DeviceToken::getToken)
                .collect(Collectors.toList());

        if (tokens.size() == 1) {
            return sendSingle(notification, tokens.get(0));
        }
        return sendMulticast(notification, tokens);
    }

    private NotificationResult sendSingle(Notification notification, String token) {
        try {
            Message message = buildMessage(notification, token);
            String response = firebaseMessaging.send(message);
            log.debug("FCM send success: messageId={}", response);
            return NotificationResult.success(response);
        } catch (FirebaseMessagingException e) {
            incrementFcmError(e.getMessagingErrorCode().name());
            log.error("FCM send failed: errorCode={}", e.getMessagingErrorCode(), e);
            return NotificationResult.failure(e.getMessage());
        }
    }

    private NotificationResult sendMulticast(Notification notification, List<String> tokens) {
        try {
            MulticastMessage message = buildMulticastMessage(notification, tokens);
            BatchResponse response = firebaseMessaging.sendEachForMulticast(message);

            int successCount = response.getSuccessCount();
            int failureCount = response.getFailureCount();
            log.info("FCM multicast: success={}, failure={}", successCount, failureCount);

            if (failureCount > 0) {
                response.getResponses().stream()
                        .filter(r -> !r.isSuccessful())
                        .forEach(r -> {
                            if (r.getException() != null) {
                                incrementFcmError(r.getException().getMessagingErrorCode().name());
                            }
                        });
            }

            if (successCount > 0) {
                return NotificationResult.success("multicast:" + successCount + "/" + tokens.size());
            }
            return NotificationResult.failure("All multicast messages failed");
        } catch (FirebaseMessagingException e) {
            incrementFcmError(e.getMessagingErrorCode().name());
            log.error("FCM multicast failed: errorCode={}", e.getMessagingErrorCode(), e);
            return NotificationResult.failure(e.getMessage());
        }
    }

    private Message buildMessage(Notification notification, String token) {
        Message.Builder builder = Message.builder()
                .setToken(token)
                .setNotification(buildFcmNotification(notification))
                .setAndroidConfig(buildAndroidConfig(notification))
                .setApnsConfig(buildApnsConfig(notification));

        builder.putAllData(buildDataPayload(notification));

        return builder.build();
    }

    private MulticastMessage buildMulticastMessage(Notification notification, List<String> tokens) {
        MulticastMessage.Builder builder = MulticastMessage.builder()
                .addAllTokens(tokens)
                .setNotification(buildFcmNotification(notification))
                .setAndroidConfig(buildAndroidConfig(notification))
                .setApnsConfig(buildApnsConfig(notification));

        builder.putAllData(buildDataPayload(notification));

        return builder.build();
    }

    private com.google.firebase.messaging.Notification buildFcmNotification(Notification notification) {
        com.google.firebase.messaging.Notification.Builder builder =
                com.google.firebase.messaging.Notification.builder()
                        .setTitle(notification.getTitle())
                        .setBody(notification.getBody());

        if (notification.getImageUrl() != null && !notification.getImageUrl().isBlank()) {
            builder.setImage(notification.getImageUrl());
        }

        return builder.build();
    }

    private AndroidConfig buildAndroidConfig(Notification notification) {
        AndroidNotification.Builder androidNotification = AndroidNotification.builder()
                .setClickAction("OPEN_ACTIVITY");

        if (notification.getSound() != null && !notification.getSound().isBlank()) {
            androidNotification.setSound(notification.getSound());
        }

        if (notification.getImageUrl() != null && !notification.getImageUrl().isBlank()) {
            androidNotification.setImage(notification.getImageUrl());
        }

        return AndroidConfig.builder()
                .setPriority(AndroidConfig.Priority.HIGH)
                .setNotification(androidNotification.build())
                .build();
    }

    private ApnsConfig buildApnsConfig(Notification notification) {
        Aps.Builder aps = Aps.builder()
                .setMutableContent(true);

        if (notification.getSound() != null && !notification.getSound().isBlank()) {
            aps.setSound(notification.getSound());
        }

        return ApnsConfig.builder()
                .setAps(aps.build())
                .putHeader("apns-priority", "10")
                .build();
    }

    private Map<String, String> buildDataPayload(Notification notification) {
        Map<String, String> data = new HashMap<>();

        if (notification.getData() != null) {
            data.putAll(notification.getData());
        }
        if (notification.getDeepLink() != null && !notification.getDeepLink().isBlank()) {
            data.put("deepLink", notification.getDeepLink());
        }
        if (notification.getImageUrl() != null && !notification.getImageUrl().isBlank()) {
            data.put("imageUrl", notification.getImageUrl());
        }
        if (notification.getSound() != null && !notification.getSound().isBlank()) {
            data.put("sound", notification.getSound());
        }

        return data;
    }

    private void incrementFcmError(String errorCode) {
        Counter.builder("notification.fcm.errors.total")
                .tag("error_code", errorCode)
                .register(meterRegistry)
                .increment();
    }
}
