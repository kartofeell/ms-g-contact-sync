package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.MatchReason;
import org.kartofelkorb.service.DuplicateMatchStorage;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

public class CsvDuplicateMatchStorage implements DuplicateMatchStorage {
    private final Path filePath;

    public CsvDuplicateMatchStorage(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public void store(List<DuplicateMatch> matches) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                     .setHeader("GroupId", "Source", "ID", "MatchReasons")
                     .build())) {

            for (DuplicateMatch match : matches) {
                String aggregatedReasons = match.matchReasons().stream()
                        .map(Enum::name)
                        .collect(Collectors.joining(", "));
                
                printer.printRecord(
                        match.groupId(),
                        match.source(),
                        match.id(),
                        aggregatedReasons
                );
            }
        }
    }
}
