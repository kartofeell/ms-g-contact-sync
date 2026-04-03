package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.service.DuplicateMatchStorage;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CsvDuplicateMatchStorage extends AbstractCsvStorage implements DuplicateMatchStorage {
    private final Path filePath;

    public CsvDuplicateMatchStorage(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public void store(List<DuplicateMatch> matches) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        List<String> headers = new ArrayList<>();
        headers.add("GroupId");
        headers.add("MatchReasons");
        headers.addAll(List.of(getContactHeaders()));

        try (BufferedWriter writer = Files.newBufferedWriter(filePath);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                     .setHeader(headers.toArray(new String[0]))
                     .build())) {

            for (DuplicateMatch match : matches) {
                String aggregatedReasons = match.matchReasons().stream()
                        .map(Enum::name)
                        .collect(Collectors.joining(", "));

                List<Object> record = new ArrayList<>();
                record.add(match.groupId());
                record.add(aggregatedReasons);
                record.addAll(getContactFields(match.contact()));

                printer.printRecord(record);
            }
        }
    }
}
