package com.generalit.notification.domain.port.out;

import com.generalit.notification.domain.model.DeviceToken;
import com.generalit.notification.domain.model.Notification;
import com.generalit.notification.domain.model.NotificationResult;

import java.util.List;

/**
 * Abstraction for push notification providers (FCM, Huawei Push Kit, APNS, etc.).
 * Implementing a new push provider requires only creating a new class
 * that implements this interface — no changes to existing code needed.
 */
public interface PushProvider {

    String getProviderName();

    boolean supports(DeviceToken target);

    NotificationResult send(Notification notification, List<DeviceToken> targets);
}
