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
                props.getProperty("azure.tenant.id", "common"),
                props.getProperty("storage.csv.path", "contacts.csv")
        );
    }
}
