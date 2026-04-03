package org.kartofelkorb.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.MatchReason;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvDuplicateMatchStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void testStoreDuplicates() throws IOException {
        Path filePath = tempDir.resolve("duplicates.csv");
        CsvDuplicateMatchStorage storage = new CsvDuplicateMatchStorage(filePath);

        Contact contact = new Contact(
                "id1", "John Doe", "John", "Doe", null, null, null, null, null, null, null, null, null,
                "Manager", "Company", "Dept", "London", "Boss", "Asst", "Pro", "http://home.com",
                Arrays.asList("john@example.com"), Arrays.asList("123456"), Arrays.asList("654321"), "987654", Collections.singletonList("im"),
                null, null, null,
                null, null, null, null,
                null, null, null, "Hotmail"
        );

        Set<MatchReason> reasons = new TreeSet<>();
        reasons.add(MatchReason.NAME);
        reasons.add(MatchReason.PHONE);

        DuplicateMatch match = new DuplicateMatch(1, contact, reasons);
        storage.store(Collections.singletonList(match));

        List<String> lines = Files.readAllLines(filePath);
        assertTrue(lines.size() >= 2);
        String header = lines.get(0);
        String data = lines.get(1);

        assertTrue(header.contains("GroupId"));
        assertTrue(header.contains("MatchReasons"));
        assertTrue(header.contains("DisplayName"));
        assertTrue(header.contains("EmailAddresses"));
        assertTrue(header.contains("Source"));

        assertTrue(data.contains("1"));
        assertTrue(data.contains("NAME, PHONE"));
        assertTrue(data.contains("John Doe"));
        assertTrue(data.contains("john@example.com"));
        assertTrue(data.contains("Hotmail"));
    }
}
