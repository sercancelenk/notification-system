package com.generalit.notification.domain.port.in;

import com.generalit.notification.domain.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface QueryNotificationUseCase {

    Notification findById(UUID id);

    Page<Notification> findByRecipientId(String recipientId, Pageable pageable);
}
