package com.generalit.notification.domain.port.in;

import com.generalit.notification.domain.model.DeviceToken;
import com.generalit.notification.domain.model.Platform;

public interface RegisterDeviceUseCase {

    DeviceToken register(String userId, String token, Platform platform);

    void unregister(String token);
}
