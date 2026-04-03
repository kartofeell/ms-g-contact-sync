package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.PhysicalAddress;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvContactStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void testStoreContacts() throws IOException {
        Path filePath = tempDir.resolve("contacts.csv");
        CsvContactStorage storage = new CsvContactStorage(filePath);

        OffsetDateTime now = OffsetDateTime.now();
        LocalDate birthday = LocalDate.now();
        List<Contact> contacts = List.of(
                new Contact("1", "John Doe", "John", "Doe", "Middle", "Johnny", "Mr.", "Jr.", "JD", "Doe, John",
                        "YomiG", "YomiS", "YomiC",
                        "Engineer", "Acme", "IT", "London", "Manager", "Assistant", "Dev", "http://acme.com",
                        List.of("john@example.com"), List.of("123"), List.of("456"), "789", List.of("im"),
                        new PhysicalAddress("Street 1", "City 1", "State 1", "Country 1", "12345"),
                        new PhysicalAddress("Home 1", "Home City", null, null, null),
                        new PhysicalAddress("Other 1", null, null, null, null),
                        birthday, "Spouse", List.of("Child"), "Notes",
                        List.of("Cat"), now, now, "TestSource"),
                new Contact("2", "Jane Smith", "Jane", "Smith", null, null, null, null, null, null,
                        null, null, null,
                        null, null, null, null, null, null, null, null,
                        List.of("jane@example.com"), List.of(), List.of(), null, List.of(),
                        null, null, null, null, null, List.of(), null,
                        List.of(), null, null, null)
        );

        storage.store(contacts);

        try (Reader reader = Files.newBufferedReader(filePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build())) {

            List<CSVRecord> records = csvParser.getRecords();
            assertEquals(2, records.size());

            CSVRecord record1 = records.get(0);
            assertEquals("1", record1.get("ID"));
            assertEquals("John Doe", record1.get("DisplayName"));
            assertEquals("YomiG", record1.get("YomiGivenName"));
            assertEquals("Engineer", record1.get("JobTitle"));
            assertEquals("Street 1", record1.get("BusinessStreet"));
            assertEquals("City 1", record1.get("BusinessCity"));
            assertEquals("State 1", record1.get("BusinessState"));
            assertEquals("Country 1", record1.get("BusinessCountry"));
            assertEquals("12345", record1.get("BusinessPostalCode"));
            assertEquals("Home 1", record1.get("HomeStreet"));
            assertEquals("Home City", record1.get("HomeCity"));
            assertEquals("Other 1", record1.get("OtherStreet"));

            CSVRecord record2 = records.get(1);
            assertEquals("2", record2.get("ID"));
            assertEquals("", record2.get("JobTitle"));
        }
    }
}
