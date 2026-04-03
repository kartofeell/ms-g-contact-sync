package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.ContactStorage;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CsvContactStorage extends AbstractCsvStorage implements ContactStorage {
    private final Path filePath;

    public CsvContactStorage(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public void store(List<Contact> contacts) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(filePath);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
                     .builder()
                     .setHeader(getContactHeaders())
                     .build())) {

            for (Contact contact : contacts) {
                printContactRecord(csvPrinter, contact);
            }
            csvPrinter.flush();
        }
    }
}
