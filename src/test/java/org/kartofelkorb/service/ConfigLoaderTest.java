package org.kartofelkorb.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.kartofelkorb.model.AppConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ConfigLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void testLoadConfig() throws IOException {
        Path configFile = tempDir.resolve("config.properties");
        String content = "azure.client.id=test-client-id\n" +
                         "azure.tenant.id=test-tenant-id\n" +
                         "storage.csv.path=test-contacts.csv";
        Files.writeString(configFile, content);

        ConfigLoader loader = new ConfigLoader(configFile.toString());
        AppConfig config = loader.load();

        assertEquals("test-client-id", config.azureClientId());
        assertEquals("test-tenant-id", config.azureTenantId());
        assertEquals("test-contacts.csv", config.storageCsvPath());
    }

    @Test
    void testLoadConfigWithDefaults() throws IOException {
        Path configFile = tempDir.resolve("config.properties");
        String content = "azure.client.id=test-client-id";
        Files.writeString(configFile, content);

        ConfigLoader loader = new ConfigLoader(configFile.toString());
        AppConfig config = loader.load();

        assertEquals("test-client-id", config.azureClientId());
        assertEquals("common", config.azureTenantId());
        assertEquals("contacts.csv", config.storageCsvPath());
    }

    @Test
    void testLoadNonExistentFile() {
        ConfigLoader loader = new ConfigLoader("non-existent.properties");
        assertThrows(IOException.class, loader::load);
    }
}
