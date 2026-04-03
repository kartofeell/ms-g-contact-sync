package org.kartofeell.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.kartofeell.model.Contact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvContactStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void testStoreContacts() throws IOException {
        Path filePath = tempDir.resolve("contacts.csv");
        CsvContactStorage storage = new CsvContactStorage(filePath);

        List<Contact> contacts = List.of(
                new Contact("1", "John Doe", "John", "Doe", List.of("john@example.com"), List.of("123-456-789")),
                new Contact("2", "Jane Smith", "Jane", "Smith", List.of("jane@example.com"), List.of("987-654-321"))
        );

        storage.store(contacts);

        try (Reader reader = Files.newBufferedReader(filePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.builder()
                     .setHeader("ID", "DisplayName", "GivenName", "Surname", "EmailAddresses", "PhoneNumbers")
                     .setSkipHeaderRecord(true)
                     .build())) {

            List<CSVRecord> records = csvParser.getRecords();
            assertEquals(2, records.size());

            CSVRecord record1 = records.get(0);
            assertEquals("1", record1.get("ID"));
            assertEquals("John Doe", record1.get("DisplayName"));
            assertEquals("john@example.com", record1.get("EmailAddresses"));
            assertEquals("123-456-789", record1.get("PhoneNumbers"));

            CSVRecord record2 = records.get(1);
            assertEquals("2", record2.get("ID"));
            assertEquals("jane@example.com", record2.get("EmailAddresses"));
            assertEquals("987-654-321", record2.get("PhoneNumbers"));
        }
    }
}
