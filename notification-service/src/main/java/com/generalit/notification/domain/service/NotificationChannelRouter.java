package com.generalit.notification.domain.service;

import com.generalit.notification.domain.model.NotificationChannel;
import com.generalit.notification.domain.port.out.NotificationSender;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class NotificationChannelRouter {

    private final Map<NotificationChannel, NotificationSender> senderMap;

    public NotificationChannelRouter(List<NotificationSender> senders) {
        this.senderMap = senders.stream()
                .collect(Collectors.toMap(NotificationSender::getChannel, Function.identity()));
    }

    public NotificationSender route(NotificationChannel channel) {
        NotificationSender sender = senderMap.get(channel);
        if (sender == null) {
            throw new UnsupportedOperationException(
                    "No sender registered for channel: " + channel);
        }
        return sender;
    }
}
