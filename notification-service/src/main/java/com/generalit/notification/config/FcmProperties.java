package com.generalit.notification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@ConfigurationProperties(prefix = "fcm")
public class FcmProperties {

    private Map<String, FcmApp> apps = new LinkedHashMap<>();
    private Connection connection = new Connection();

    public Map<String, FcmApp> getApps() { return apps; }
    public void setApps(Map<String, FcmApp> apps) { this.apps = apps; }
    public Connection getConnection() { return connection; }
    public void setConnection(Connection connection) { this.connection = connection; }

    public static class FcmApp {
        private int id;
        private String projectId;
        private String bundleId;
        private String appName;
        private Map<String, String> props = new LinkedHashMap<>();

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getProjectId() { return projectId; }
        public void setProjectId(String projectId) { this.projectId = projectId; }
        public String getBundleId() { return bundleId; }
        public void setBundleId(String bundleId) { this.bundleId = bundleId; }
        public String getAppName() { return appName; }
        public void setAppName(String appName) { this.appName = appName; }
        public Map<String, String> getProps() { return props; }
        public void setProps(Map<String, String> props) { this.props = props; }
    }

    public static class Connection {
        private int connectTimeout = 3000;
        private int readTimeout = 5000;

        public int getConnectTimeout() { return connectTimeout; }
        public void setConnectTimeout(int connectTimeout) { this.connectTimeout = connectTimeout; }
        public int getReadTimeout() { return readTimeout; }
        public void setReadTimeout(int readTimeout) { this.readTimeout = readTimeout; }
    }
}
