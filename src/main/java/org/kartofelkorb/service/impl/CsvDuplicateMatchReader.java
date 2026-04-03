package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.MatchReason;
import org.kartofelkorb.service.DuplicateMatchReader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class CsvDuplicateMatchReader extends AbstractCsvReader implements DuplicateMatchReader {
    private final Path filePath;

    public CsvDuplicateMatchReader(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<DuplicateMatch> readAll() throws IOException {
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        List<DuplicateMatch> matches = new ArrayList<>();
        try (Reader reader = Files.newBufferedReader(filePath);
             CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .build())) {

            for (CSVRecord record : csvParser) {
                int groupId = Integer.parseInt(getSafeString(record, "GroupId"));
                String matchReasonsStr = getSafeString(record, "MatchReasons");
                Set<MatchReason> matchReasons = new TreeSet<>();
                if (matchReasonsStr != null && !matchReasonsStr.isEmpty()) {
                    for (String r : matchReasonsStr.split(",")) {
                        matchReasons.add(MatchReason.valueOf(r.trim()));
                    }
                }

                Contact contact = getSafeContact(record);
                matches.add(new DuplicateMatch(groupId, contact, matchReasons));
            }
        }
        return matches;
    }
}
