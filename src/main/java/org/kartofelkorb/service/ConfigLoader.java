package org.kartofelkorb.service;

import org.kartofelkorb.model.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private static final Logger logger = LoggerFactory.getLogger(ConfigLoader.class);
    private final String configPath;

    public ConfigLoader(String configPath) {
        this.configPath = configPath;
    }

    public AppConfig load() throws IOException {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(configPath)) {
            props.load(input);
        }

        validate(props);

        return new AppConfig(
                props.getProperty("azure.client.id"),
                props.getProperty("google.client.id"),
                props.getProperty("google.client.secret"),
                props.getProperty("storage.csv.path.hotmail", "hotmail_contacts.csv"),
                props.getProperty("storage.csv.path.gmail", "gmail_contacts.csv"),
                props.getProperty("storage.csv.path.contactenated", "contactenated_contacts.csv"),
                props.getProperty("storage.vcard.path", "contactenated_contacts.vcf"),
                props.getProperty("storage.csv.path.duplicates", "duplicates.csv"),
                props.getProperty("storage.csv.path.merged_resolutions", "merged_resolutions.csv"),
                props.getProperty("storage.csv.path.cleanup", "cleanup_contacts.csv"),
                props.getProperty("storage.csv.path.replication", "replication_operations.csv"),
                props.getProperty("storage.csv.path.hotmail.sync.resolutions", "hotmail_sync_resolutions.csv"),
                props.getProperty("storage.csv.path.gmail.sync.resolutions", "gmail_sync_resolutions.csv")
        );
    }

    private void validate(Properties props) {
        String azureId = props.getProperty("azure.client.id");
        if (azureId == null || azureId.isBlank() || azureId.contains("YOUR_CLIENT_ID")) {
            logger.warn("Microsoft Azure client ID is not configured. Microsoft synchronization will be unavailable.");
        }
        
        String googleId = props.getProperty("google.client.id");
        String googleSecret = props.getProperty("google.client.secret");
        if (googleId == null || googleId.isBlank() || googleId.contains("YOUR_GOOGLE_CLIENT_ID") ||
            googleSecret == null || googleSecret.isBlank() || googleSecret.contains("YOUR_GOOGLE_CLIENT_SECRET")) {
            logger.warn("Google client ID or secret is not configured. Google synchronization will be unavailable.");
        }
    }
}
