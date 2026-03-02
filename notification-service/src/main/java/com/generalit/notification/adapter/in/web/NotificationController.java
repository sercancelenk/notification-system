package com.generalit.notification.adapter.in.web;

import com.generalit.notification.adapter.in.web.dto.NotificationResponseDto;
import com.generalit.notification.adapter.in.web.dto.SendNotificationRequestDto;
import com.generalit.notification.adapter.in.web.mapper.NotificationMapper;
import com.generalit.notification.domain.model.Notification;
import com.generalit.notification.domain.model.NotificationRequest;
import com.generalit.notification.domain.port.in.QueryNotificationUseCase;
import com.generalit.notification.domain.port.in.SendNotificationUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notifications", description = "Notification management APIs")
public class NotificationController {

    private final SendNotificationUseCase sendNotificationUseCase;
    private final QueryNotificationUseCase queryNotificationUseCase;
    private final NotificationMapper mapper;

    public NotificationController(SendNotificationUseCase sendNotificationUseCase,
                                  QueryNotificationUseCase queryNotificationUseCase,
                                  NotificationMapper mapper) {
        this.sendNotificationUseCase = sendNotificationUseCase;
        this.queryNotificationUseCase = queryNotificationUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Send a notification")
    public ResponseEntity<NotificationResponseDto> send(
            @Valid @RequestBody SendNotificationRequestDto request) {
        NotificationRequest domainRequest = mapper.toDomain(request);
        Notification notification = sendNotificationUseCase.send(domainRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(notification));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get notification by ID")
    public ResponseEntity<NotificationResponseDto> findById(@PathVariable UUID id) {
        Notification notification = queryNotificationUseCase.findById(id);
        return ResponseEntity.ok(mapper.toDto(notification));
    }

    @GetMapping
    @Operation(summary = "Get notifications by recipient ID")
    public ResponseEntity<Page<NotificationResponseDto>> findByRecipientId(
            @RequestParam String recipientId,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<NotificationResponseDto> page = queryNotificationUseCase
                .findByRecipientId(recipientId, pageable)
                .map(mapper::toDto);
        return ResponseEntity.ok(page);
    }
}
