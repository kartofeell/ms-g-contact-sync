package org.kartofelkorb.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.Operation;
import org.kartofelkorb.model.PhysicalAddress;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvResolutionReaderTest {

    private Path tempFile;
    private CsvResolutionStorage storage;
    private CsvResolutionReader reader;

    @BeforeEach
    void setUp() throws IOException {
        tempFile = Files.createTempFile("resolutions", ".csv");
        storage = new CsvResolutionStorage(tempFile);
        reader = new CsvResolutionReader(tempFile);
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
    }

    @Test
    void testStoreAndReadResolutions() throws IOException {
        Contact contact = new Contact(
                "id1", "John Doe", "John", "Doe", "M", "Johnny", "Mr.", "Jr.", "JD", "Doe, John",
                "Jon", "Do", "Acme",
                "Engineer", "Acme Corp", "Engineering", "NY", "Boss", "Asst", "Dev", "http://acme.com",
                Arrays.asList("john@acme.com", "john.doe@gmail.com"),
                Collections.singletonList("+123456789"),
                Collections.singletonList("+987654321"),
                "+111111111",
                Collections.singletonList("john_skype"),
                new PhysicalAddress("123 Work St", "Work City", "WS", "Workland", "10001"),
                new PhysicalAddress("456 Home St", "Home City", "HS", "Homeland", "20002"),
                new PhysicalAddress("789 Other St", "Other City", "OS", "Otherland", "30003"),
                LocalDate.of(1990, 1, 1),
                "Jane Doe",
                Arrays.asList("Child1", "Child2"),
                "Great guy",
                Arrays.asList("VIP", "Friend"),
                OffsetDateTime.parse("2023-01-01T10:00:00Z"),
                OffsetDateTime.parse("2023-01-02T10:00:00Z"),
                "Hotmail"
        );

        List<ContactResolution> resolutions = Arrays.asList(
                new ContactResolution(Operation.UPDATE, contact),
                new ContactResolution(Operation.DELETE, new Contact(
                        "id2", "Old John", null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                        Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), null, Collections.emptyList(),
                        null, null, null, null, null, Collections.emptyList(), null, Collections.emptyList(), null, null, "Gmail"
                ))
        );

        storage.store(resolutions);

        List<ContactResolution> readResolutions = reader.readAll();

        assertEquals(2, readResolutions.size());

        ContactResolution res1 = readResolutions.get(0);
        assertEquals(Operation.UPDATE, res1.operation());
        Contact c1 = res1.contact();
        assertEquals("id1", c1.id());
        assertEquals("John Doe", c1.displayName());
        assertEquals(Arrays.asList("john@acme.com", "john.doe@gmail.com"), c1.emailAddresses());
        assertEquals("123 Work St", c1.businessAddress().street());
        assertEquals(LocalDate.of(1990, 1, 1), c1.birthday());
        assertEquals("Hotmail", c1.source());

        ContactResolution res2 = readResolutions.get(1);
        assertEquals(Operation.DELETE, res2.operation());
        assertEquals("id2", res2.contact().id());
        assertEquals("Old John", res2.contact().displayName());
    }

    @Test
    void testReadNonExistentFile() throws IOException {
        CsvResolutionReader nonExistentReader = new CsvResolutionReader(Path.of("does_not_exist.csv"));
        assertTrue(nonExistentReader.readAll().isEmpty());
    }

    @Test
    void testMissingOperationThrowsException() throws IOException {
        Files.writeString(tempFile, "Operation,ID\n,id1");
        assertThrows(IOException.class, () -> reader.readAll());
    }
}
