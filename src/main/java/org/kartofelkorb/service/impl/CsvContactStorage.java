package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.PhysicalAddress;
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
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(filePath);
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
                     .builder()
                     .setHeader(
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
                        safeJoin(contact.emailAddresses()),
                        safeJoin(contact.businessPhones()),
                        safeJoin(contact.homePhones()),
                        contact.mobilePhone(),
                        safeJoin(contact.imAddresses()),
                        getStreet(contact.businessAddress()),
                        getCity(contact.businessAddress()),
                        getState(contact.businessAddress()),
                        getCountry(contact.businessAddress()),
                        getPostalCode(contact.businessAddress()),
                        getStreet(contact.homeAddress()),
                        getCity(contact.homeAddress()),
                        getState(contact.homeAddress()),
                        getCountry(contact.homeAddress()),
                        getPostalCode(contact.homeAddress()),
                        getStreet(contact.otherAddress()),
                        getCity(contact.otherAddress()),
                        getState(contact.otherAddress()),
                        getCountry(contact.otherAddress()),
                        getPostalCode(contact.otherAddress()),
                        contact.birthday(),
                        contact.spouseName(),
                        safeJoin(contact.children()),
                        contact.personalNotes(),
                        safeJoin(contact.categories()),
                        contact.createdDateTime(),
                        contact.lastModifiedDateTime(),
                        contact.source()
                );
            }
            csvPrinter.flush();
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
