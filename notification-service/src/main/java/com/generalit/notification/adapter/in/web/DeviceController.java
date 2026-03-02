package com.generalit.notification.adapter.in.web;

import com.generalit.notification.adapter.in.web.dto.DeviceTokenResponseDto;
import com.generalit.notification.adapter.in.web.dto.RegisterDeviceRequestDto;
import com.generalit.notification.adapter.in.web.mapper.NotificationMapper;
import com.generalit.notification.domain.model.DeviceToken;
import com.generalit.notification.domain.model.Platform;
import com.generalit.notification.domain.port.in.RegisterDeviceUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/devices")
@Tag(name = "Devices", description = "Device token management APIs")
public class DeviceController {

    private final RegisterDeviceUseCase registerDeviceUseCase;
    private final NotificationMapper mapper;

    public DeviceController(RegisterDeviceUseCase registerDeviceUseCase,
                            NotificationMapper mapper) {
        this.registerDeviceUseCase = registerDeviceUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Register a device token")
    public ResponseEntity<DeviceTokenResponseDto> register(
            @Valid @RequestBody RegisterDeviceRequestDto request) {
        Platform platform = Platform.valueOf(request.platform().toUpperCase());
        DeviceToken deviceToken = registerDeviceUseCase.register(
                request.userId(), request.token(), platform);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(deviceToken));
    }

    @DeleteMapping("/{token}")
    @Operation(summary = "Unregister a device token")
    public ResponseEntity<Void> unregister(@PathVariable String token) {
        registerDeviceUseCase.unregister(token);
        return ResponseEntity.noContent().build();
    }
}
