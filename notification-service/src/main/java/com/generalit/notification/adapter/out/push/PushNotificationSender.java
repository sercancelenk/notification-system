package com.generalit.notification.adapter.out.push;

import com.generalit.notification.domain.model.DeviceToken;
import com.generalit.notification.domain.model.Notification;
import com.generalit.notification.domain.model.NotificationChannel;
import com.generalit.notification.domain.model.NotificationResult;
import com.generalit.notification.domain.port.out.NotificationSender;
import com.generalit.notification.domain.port.out.PushProvider;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * PUSH channel sender that delegates to registered PushProvider implementations.
 * Supports multiple providers simultaneously — each device token is routed to
 * the first provider that supports it.
 *
 * To add a new push provider (e.g., Huawei Push Kit):
 * 1. Create a class implementing PushProvider
 * 2. Annotate with @Component
 * 3. Done — it will be auto-discovered and used here
 */
@Component
public class PushNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(PushNotificationSender.class);

    private final List<PushProvider> providers;
    private final MeterRegistry meterRegistry;

    public PushNotificationSender(List<PushProvider> providers,
                                  MeterRegistry meterRegistry) {
        this.providers = providers;
        log.info("Push providers registered: {}",
                providers.stream().map(PushProvider::getProviderName).collect(Collectors.joining(", ")));
        this.meterRegistry = meterRegistry;
    }

    @Override
    public NotificationChannel getChannel() {
        return NotificationChannel.PUSH;
    }

    @Override
    public NotificationResult send(Notification notification, List<DeviceToken> targets) {
        Map<PushProvider, List<DeviceToken>> routingMap = routeTargets(targets);

        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (Map.Entry<PushProvider, List<DeviceToken>> entry : routingMap.entrySet()) {
            PushProvider provider = entry.getKey();
            List<DeviceToken> providerTargets = entry.getValue();

            log.debug("Sending via {}: {} targets", provider.getProviderName(), providerTargets.size());
            NotificationResult result = provider.send(notification, providerTargets);

            if (result.success()) {
                successMessages.add(provider.getProviderName() + ":" + result.messageId());
            } else {
                failureMessages.add(provider.getProviderName() + ":" + result.errorMessage());
            }
        }

        if (!successMessages.isEmpty()) {
            return NotificationResult.success(String.join("; ", successMessages));
        }
        return NotificationResult.failure(String.join("; ", failureMessages));
    }

    private Map<PushProvider, List<DeviceToken>> routeTargets(List<DeviceToken> targets) {
        return targets.stream()
                .collect(Collectors.groupingBy(this::findProvider));
    }

    private PushProvider findProvider(DeviceToken target) {
        return providers.stream()
                .filter(p -> p.supports(target))
                .findFirst()
                .orElseThrow(() -> new UnsupportedOperationException(
                        "No push provider supports platform: " + target.getPlatform()));
    }
}
