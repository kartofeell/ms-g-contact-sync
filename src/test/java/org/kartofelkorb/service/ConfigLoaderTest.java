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
                         "google.client.id=test-google-id\n" +
                         "google.client.secret=test-google-secret\n" +
                         "storage.csv.path.hotmail=test-hotmail-contacts.csv\n" +
                         "storage.csv.path.gmail=test-gmail-contacts.csv\n" +
                         "storage.csv.path.contactenated=test-contactenated-contacts.csv\n" +
                         "storage.vcard.path=test-vcard-contacts.vcf\n" +
                         "storage.csv.path.duplicates=test-duplicates.csv\n" +
                         "storage.csv.path.merged_resolutions=test-merged-resolutions.csv";
        Files.writeString(configFile, content);

        ConfigLoader loader = new ConfigLoader(configFile.toString());
        AppConfig config = loader.load();

        assertEquals("test-client-id", config.azureClientId());
        assertEquals("test-google-id", config.googleClientId());
        assertEquals("test-google-secret", config.googleClientSecret());
        assertEquals("test-hotmail-contacts.csv", config.hotmailCsvPath());
        assertEquals("test-gmail-contacts.csv", config.gmailCsvPath());
        assertEquals("test-contactenated-contacts.csv", config.contactenatedCsvPath());
        assertEquals("test-vcard-contacts.vcf", config.vcardPath());
        assertEquals("test-duplicates.csv", config.duplicatesCsvPath());
        assertEquals("test-merged-resolutions.csv", config.mergedResolutionsCsvPath());
    }

    @Test
    void testLoadConfigWithDefaults() throws IOException {
        Path configFile = tempDir.resolve("config.properties");
        String content = "azure.client.id=test-client-id\n" +
                         "google.client.id=test-google-id\n" +
                         "google.client.secret=test-google-secret";
        Files.writeString(configFile, content);

        ConfigLoader loader = new ConfigLoader(configFile.toString());
        AppConfig config = loader.load();

        assertEquals("test-client-id", config.azureClientId());
        assertEquals("test-google-id", config.googleClientId());
        assertEquals("test-google-secret", config.googleClientSecret());
        assertEquals("hotmail_contacts.csv", config.hotmailCsvPath());
        assertEquals("gmail_contacts.csv", config.gmailCsvPath());
        assertEquals("contactenated_contacts.csv", config.contactenatedCsvPath());
        assertEquals("contactenated_contacts.vcf", config.vcardPath());
        assertEquals("duplicates.csv", config.duplicatesCsvPath());
        assertEquals("merged_resolutions.csv", config.mergedResolutionsCsvPath());
    }

    @Test
    void testLoadNonExistentFile() {
        ConfigLoader loader = new ConfigLoader("non-existent.properties");
        assertThrows(IOException.class, loader::load);
    }
}