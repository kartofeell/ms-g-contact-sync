package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.Operation;
import org.kartofelkorb.model.PhysicalAddress;
import org.kartofelkorb.service.ResolutionReader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CsvResolutionReader implements ResolutionReader {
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

                Contact contact = new Contact(
                        getSafeString(record, "ID"),
                        getSafeString(record, "DisplayName"),
                        getSafeString(record, "GivenName"),
                        getSafeString(record, "Surname"),
                        getSafeString(record, "MiddleName"),
                        getSafeString(record, "NickName"),
                        getSafeString(record, "Title"),
                        getSafeString(record, "Generation"),
                        getSafeString(record, "Initials"),
                        getSafeString(record, "FileAs"),
                        getSafeString(record, "YomiGivenName"),
                        getSafeString(record, "YomiSurname"),
                        getSafeString(record, "YomiCompanyName"),
                        getSafeString(record, "JobTitle"),
                        getSafeString(record, "CompanyName"),
                        getSafeString(record, "Department"),
                        getSafeString(record, "OfficeLocation"),
                        getSafeString(record, "Manager"),
                        getSafeString(record, "AssistantName"),
                        getSafeString(record, "Profession"),
                        getSafeString(record, "BusinessHomePage"),
                        getSafeList(record, "EmailAddresses"),
                        getSafeList(record, "BusinessPhones"),
                        getSafeList(record, "HomePhones"),
                        getSafeString(record, "MobilePhone"),
                        getSafeList(record, "IMAddresses"),
                        getSafeAddress(record, "Business"),
                        getSafeAddress(record, "Home"),
                        getSafeAddress(record, "Other"),
                        getSafeLocalDate(record, "Birthday"),
                        getSafeString(record, "SpouseName"),
                        getSafeList(record, "Children"),
                        getSafeString(record, "PersonalNotes"),
                        getSafeList(record, "Categories"),
                        getSafeOffsetDateTime(record, "CreatedDateTime"),
                        getSafeOffsetDateTime(record, "LastModifiedDateTime"),
                        getSafeString(record, "Source")
                );

                resolutions.add(new ContactResolution(operation, contact));
            }
        }
        return resolutions;
    }

    private String getSafeString(CSVRecord record, String column) {
        if (record.isMapped(column)) {
            String val = record.get(column);
            return (val == null || val.isEmpty()) ? null : val;
        }
        return null;
    }

    private List<String> getSafeList(CSVRecord record, String column) {
        String val = getSafeString(record, column);
        if (val == null) return new ArrayList<>();
        return Arrays.asList(val.split(";"));
    }

    private PhysicalAddress getSafeAddress(CSVRecord record, String prefix) {
        String street = getSafeString(record, prefix + "Street");
        String city = getSafeString(record, prefix + "City");
        String state = getSafeString(record, prefix + "State");
        String country = getSafeString(record, prefix + "Country");
        String postalCode = getSafeString(record, prefix + "PostalCode");

        if (street == null && city == null && state == null && country == null && postalCode == null) {
            return null;
        }
        return new PhysicalAddress(street, city, state, country, postalCode);
    }

    private LocalDate getSafeLocalDate(CSVRecord record, String column) {
        String val = getSafeString(record, column);
        if (val == null) return null;
        try {
            return LocalDate.parse(val);
        } catch (Exception e) {
            return null;
        }
    }

    private OffsetDateTime getSafeOffsetDateTime(CSVRecord record, String column) {
        String val = getSafeString(record, column);
        if (val == null) return null;
        try {
            return OffsetDateTime.parse(val);
        } catch (Exception e) {
            return null;
        }
    }
}
