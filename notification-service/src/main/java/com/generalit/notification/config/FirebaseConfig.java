package com.generalit.notification.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
public class FirebaseConfig {

    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    private final FcmProperties fcmProperties;
    private final ObjectMapper objectMapper;

    public FirebaseConfig(FcmProperties fcmProperties, ObjectMapper objectMapper) {
        this.fcmProperties = fcmProperties;
        this.objectMapper = objectMapper;
    }

    @Bean
    public Map<String, FirebaseApp> firebaseApps() throws IOException {
        Map<String, FirebaseApp> apps = new LinkedHashMap<>();

        for (Map.Entry<String, FcmProperties.FcmApp> entry : fcmProperties.getApps().entrySet()) {
            FcmProperties.FcmApp appConfig = entry.getValue();
            String appName = appConfig.getAppName();

            if (FirebaseApp.getApps().stream().anyMatch(a -> a.getName().equals(appName))) {
                apps.put(appName, FirebaseApp.getInstance(appName));
                log.info("Firebase app already initialized: {}", appName);
                continue;
            }

            GoogleCredentials credentials = buildCredentials(appConfig.getProps());
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .setProjectId(appConfig.getProjectId())
                    .build();

            FirebaseApp app = FirebaseApp.initializeApp(options, appName);
            apps.put(appName, app);
            log.info("Firebase app initialized: name={}, projectId={}", appName, appConfig.getProjectId());
        }

        return apps;
    }

    @Bean
    public Map<String, FirebaseMessaging> firebaseMessagingMap(Map<String, FirebaseApp> firebaseApps) {
        Map<String, FirebaseMessaging> messagingMap = new LinkedHashMap<>();
        firebaseApps.forEach((name, app) ->
                messagingMap.put(name, FirebaseMessaging.getInstance(app)));
        return messagingMap;
    }

    /**
     * Provides the default (first registered) FirebaseMessaging instance
     * for backward compatibility and simple single-app use cases.
     */
    @Bean
    public FirebaseMessaging firebaseMessaging(Map<String, FirebaseMessaging> firebaseMessagingMap) {
        return firebaseMessagingMap.values().iterator().next();
    }

    private GoogleCredentials buildCredentials(Map<String, String> props) throws IOException {
        try {
            String json = objectMapper.writeValueAsString(props);
            return GoogleCredentials.fromStream(
                    new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize Firebase service account properties", e);
        }
    }
}
