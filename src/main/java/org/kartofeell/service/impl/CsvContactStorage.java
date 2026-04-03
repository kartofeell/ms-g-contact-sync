package org.kartofeell.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.kartofeell.model.Contact;
import org.kartofeell.service.ContactStorage;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CsvContactStorage implements ContactStorage {
    private final Path filePath;

    public CsvContactStorage(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public void store(List<Contact> contacts) throws IOException {
        Files.createDirectories(filePath.getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(filePath);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
                     .builder()
                     .setHeader("ID", "DisplayName", "GivenName", "Surname", "EmailAddresses", "PhoneNumbers")
                     .build())) {

            for (Contact contact : contacts) {
                csvPrinter.printRecord(
                        contact.id(),
                        contact.displayName(),
                        contact.givenName(),
                        contact.surname(),
                        String.join(";", contact.emailAddresses()),
                        String.join(";", contact.phoneNumbers())
                );
            }
            csvPrinter.flush();
        }
    }
}
