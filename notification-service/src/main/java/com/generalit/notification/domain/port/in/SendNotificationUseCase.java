package com.generalit.notification.domain.port.in;

import com.generalit.notification.domain.model.Notification;
import com.generalit.notification.domain.model.NotificationRequest;

public interface SendNotificationUseCase {

    Notification send(NotificationRequest request);
}
