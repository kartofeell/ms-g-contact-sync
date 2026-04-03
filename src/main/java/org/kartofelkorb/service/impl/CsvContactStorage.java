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
                     .setHeader(
                             "ID", "DisplayName", "GivenName", "Surname", "MiddleName", "NickName", "Title", "Generation", "Initials", "FileAs",
                             "YomiGivenName", "YomiSurname", "YomiCompanyName",
                             "JobTitle", "CompanyName", "Department", "OfficeLocation", "Manager", "AssistantName", "Profession", "BusinessHomePage",
                             "EmailAddresses", "BusinessPhones", "HomePhones", "MobilePhone", "IMAddresses",
                             "BusinessAddress", "HomeAddress", "OtherAddress",
                             "Birthday", "SpouseName", "Children", "PersonalNotes",
                             "Categories", "CreatedDateTime", "LastModifiedDateTime"
                     )
                     .build())) {

            for (Contact contact : contacts) {
                csvPrinter.printRecord(
                        contact.id(),
                        contact.displayName(),
                        contact.givenName(),
                        contact.surname(),
                        contact.middleName(),
                        contact.nickName(),
                        contact.title(),
                        contact.generation(),
                        contact.initials(),
                        contact.fileAs(),
                        contact.yomiGivenName(),
                        contact.yomiSurname(),
                        contact.yomiCompanyName(),
                        contact.jobTitle(),
                        contact.companyName(),
                        contact.department(),
                        contact.officeLocation(),
                        contact.manager(),
                        contact.assistantName(),
                        contact.profession(),
                        contact.businessHomePage(),
                        String.join(";", contact.emailAddresses()),
                        String.join(";", contact.businessPhones()),
                        String.join(";", contact.homePhones()),
                        contact.mobilePhone(),
                        String.join(";", contact.imAddresses()),
                        contact.businessAddress(),
                        contact.homeAddress(),
                        contact.otherAddress(),
                        contact.birthday(),
                        contact.spouseName(),
                        String.join(";", contact.children()),
                        contact.personalNotes(),
                        String.join(";", contact.categories()),
                        contact.createdDateTime(),
                        contact.lastModifiedDateTime()
                );
            }
            csvPrinter.flush();
        }
    }
}
