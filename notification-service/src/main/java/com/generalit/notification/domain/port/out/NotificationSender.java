package com.generalit.notification.domain.port.out;

import com.generalit.notification.domain.model.DeviceToken;
import com.generalit.notification.domain.model.Notification;
import com.generalit.notification.domain.model.NotificationChannel;
import com.generalit.notification.domain.model.NotificationResult;

import java.util.List;

public interface NotificationSender {

    NotificationChannel getChannel();

    NotificationResult send(Notification notification, List<DeviceToken> targets);
}
