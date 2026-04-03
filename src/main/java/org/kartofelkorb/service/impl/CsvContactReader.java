package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.ContactReader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvContactReader extends AbstractCsvReader implements ContactReader {
    private final Path filePath;

    public CsvContactReader(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<Contact> readAll() throws IOException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        List<Contact> contacts = new ArrayList<>();
        try (Reader reader = Files.newBufferedReader(filePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build())) {

            for (CSVRecord record : csvParser) {
                contacts.add(getSafeContact(record));
            }
        }
        return contacts;
    }
}
