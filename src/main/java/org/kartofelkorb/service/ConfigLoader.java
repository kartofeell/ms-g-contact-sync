package org.kartofelkorb.service;

import org.kartofelkorb.model.AppConfig;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private final String configPath;

    public ConfigLoader(String configPath) {
        this.configPath = configPath;
    }

    public AppConfig load() throws IOException {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(configPath)) {
            props.load(input);
        }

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
}
