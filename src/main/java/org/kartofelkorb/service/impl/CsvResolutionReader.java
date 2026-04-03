package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.Operation;
import org.kartofelkorb.service.ResolutionReader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvResolutionReader extends AbstractCsvReader implements ResolutionReader {
    private final Path filePath;

    public CsvResolutionReader(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<ContactResolution> readAll() throws IOException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        List<ContactResolution> resolutions = new ArrayList<>();
        try (Reader reader = Files.newBufferedReader(filePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build())) {

            for (CSVRecord record : csvParser) {
                String opStr = getSafeString(record, "Operation");
                if (opStr == null) {
                    throw new IOException("Missing or empty 'Operation' column in CSV record at line " + record.getRecordNumber());
                }
                Operation operation = Operation.valueOf(opStr);
                Contact contact = getSafeContact(record);
                resolutions.add(new ContactResolution(operation, contact));
            }
        }
        return resolutions;
    }
}
