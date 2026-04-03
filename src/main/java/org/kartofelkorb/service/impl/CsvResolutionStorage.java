package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.ResolutionStorage;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvResolutionStorage extends AbstractCsvStorage implements ResolutionStorage {
    private final Path filePath;

    public CsvResolutionStorage(Path filePath) {
        this.filePath = filePath;
    }

    @Override
    public void store(List<ContactResolution> resolutions) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        List<String> headers = new ArrayList<>();
        headers.add("Operation");
        headers.addAll(List.of(getContactHeaders()));

        try (BufferedWriter writer = Files.newBufferedWriter(filePath);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                     .setHeader(headers.toArray(new String[0]))
                     .build())) {

            for (ContactResolution resolution : resolutions) {
                List<Object> record = new ArrayList<>();
                record.add(resolution.operation().name());
                record.addAll(getContactFields(resolution.contact()));

                printer.printRecord(record);
            }
        }
    }
}
