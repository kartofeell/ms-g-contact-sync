package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.MatchReason;
import org.kartofelkorb.model.PhysicalAddress;
import org.kartofelkorb.service.DuplicateMatchStorage;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CsvDuplicateMatchStorage implements DuplicateMatchStorage {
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
        try (BufferedWriter writer = Files.newBufferedWriter(filePath);
             CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                     .setHeader(
                             "GroupId", "MatchReasons",
                             "ID", "DisplayName", "GivenName", "Surname", "MiddleName", "NickName", "Title", "Generation", "Initials", "FileAs",
                             "YomiGivenName", "YomiSurname", "YomiCompanyName",
                             "JobTitle", "CompanyName", "Department", "OfficeLocation", "Manager", "AssistantName", "Profession", "BusinessHomePage",
                             "EmailAddresses", "BusinessPhones", "HomePhones", "MobilePhone", "IMAddresses",
                             "BusinessStreet", "BusinessCity", "BusinessState", "BusinessCountry", "BusinessPostalCode",
                             "HomeStreet", "HomeCity", "HomeState", "HomeCountry", "HomePostalCode",
                             "OtherStreet", "OtherCity", "OtherState", "OtherCountry", "OtherPostalCode",
                             "Birthday", "SpouseName", "Children", "PersonalNotes",
                             "Categories", "CreatedDateTime", "LastModifiedDateTime", "Source"
                     )
                     .build())) {

            for (DuplicateMatch match : matches) {
                Contact contact = match.contact();
                String aggregatedReasons = match.matchReasons().stream()
                        .map(Enum::name)
                        .collect(Collectors.joining(", "));

                List<Object> record = new ArrayList<>();
                record.add(match.groupId());
                record.add(aggregatedReasons);
                record.add(contact.id());
                record.add(contact.displayName());
                record.add(contact.givenName());
                record.add(contact.surname());
                record.add(contact.middleName());
                record.add(contact.nickName());
                record.add(contact.title());
                record.add(contact.generation());
                record.add(contact.initials());
                record.add(contact.fileAs());
                record.add(contact.yomiGivenName());
                record.add(contact.yomiSurname());
                record.add(contact.yomiCompanyName());
                record.add(contact.jobTitle());
                record.add(contact.companyName());
                record.add(contact.department());
                record.add(contact.officeLocation());
                record.add(contact.manager());
                record.add(contact.assistantName());
                record.add(contact.profession());
                record.add(contact.businessHomePage());
                record.add(safeJoin(contact.emailAddresses()));
                record.add(safeJoin(contact.businessPhones()));
                record.add(safeJoin(contact.homePhones()));
                record.add(contact.mobilePhone());
                record.add(safeJoin(contact.imAddresses()));
                record.add(getStreet(contact.businessAddress()));
                record.add(getCity(contact.businessAddress()));
                record.add(getState(contact.businessAddress()));
                record.add(getCountry(contact.businessAddress()));
                record.add(getPostalCode(contact.businessAddress()));
                record.add(getStreet(contact.homeAddress()));
                record.add(getCity(contact.homeAddress()));
                record.add(getState(contact.homeAddress()));
                record.add(getCountry(contact.homeAddress()));
                record.add(getPostalCode(contact.homeAddress()));
                record.add(getStreet(contact.otherAddress()));
                record.add(getCity(contact.otherAddress()));
                record.add(getState(contact.otherAddress()));
                record.add(getCountry(contact.otherAddress()));
                record.add(getPostalCode(contact.otherAddress()));
                record.add(contact.birthday());
                record.add(contact.spouseName());
                record.add(safeJoin(contact.children()));
                record.add(contact.personalNotes());
                record.add(safeJoin(contact.categories()));
                record.add(contact.createdDateTime());
                record.add(contact.lastModifiedDateTime());
                record.add(contact.source());

                printer.printRecord(record);
            }
        }
    }

    private String safeJoin(List<String> list) {
        return list == null ? "" : String.join(";", list);
    }

    private String getStreet(PhysicalAddress address) { return address != null ? address.street() : null; }
    private String getCity(PhysicalAddress address) { return address != null ? address.city() : null; }
    private String getState(PhysicalAddress address) { return address != null ? address.state() : null; }
    private String getCountry(PhysicalAddress address) { return address != null ? address.countryOrRegion() : null; }
    private String getPostalCode(PhysicalAddress address) { return address != null ? address.postalCode() : null; }
}
