package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVPrinter;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.PhysicalAddress;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractCsvStorage {

    protected String safeJoin(List<String> list) {
        return list == null ? "" : String.join(";", list);
    }

    protected String getStreet(PhysicalAddress address) { return address != null ? address.street() : null; }
    protected String getCity(PhysicalAddress address) { return address != null ? address.city() : null; }
    protected String getState(PhysicalAddress address) { return address != null ? address.state() : null; }
    protected String getCountry(PhysicalAddress address) { return address != null ? address.countryOrRegion() : null; }
    protected String getPostalCode(PhysicalAddress address) { return address != null ? address.postalCode() : null; }

    protected void printContactRecord(CSVPrinter csvPrinter, Contact contact) throws IOException {
        csvPrinter.printRecord(getContactFields(contact));
    }

    protected List<Object> getContactFields(Contact contact) {
        List<Object> fields = new ArrayList<>();
        fields.add(contact.id());
        fields.add(contact.displayName());
        fields.add(contact.givenName());
        fields.add(contact.surname());
        fields.add(contact.middleName());
        fields.add(contact.nickName());
        fields.add(contact.title());
        fields.add(contact.generation());
        fields.add(contact.initials());
        fields.add(contact.fileAs());
        fields.add(contact.yomiGivenName());
        fields.add(contact.yomiSurname());
        fields.add(contact.yomiCompanyName());
        fields.add(contact.jobTitle());
        fields.add(contact.companyName());
        fields.add(contact.department());
        fields.add(contact.officeLocation());
        fields.add(contact.manager());
        fields.add(contact.assistantName());
        fields.add(contact.profession());
        fields.add(contact.businessHomePage());
        fields.add(safeJoin(contact.emailAddresses()));
        fields.add(safeJoin(contact.businessPhones()));
        fields.add(safeJoin(contact.homePhones()));
        fields.add(contact.mobilePhone());
        fields.add(safeJoin(contact.imAddresses()));
        fields.add(getStreet(contact.businessAddress()));
        fields.add(getCity(contact.businessAddress()));
        fields.add(getState(contact.businessAddress()));
        fields.add(getCountry(contact.businessAddress()));
        fields.add(getPostalCode(contact.businessAddress()));
        fields.add(getStreet(contact.homeAddress()));
        fields.add(getCity(contact.homeAddress()));
        fields.add(getState(contact.homeAddress()));
        fields.add(getCountry(contact.homeAddress()));
        fields.add(getPostalCode(contact.homeAddress()));
        fields.add(getStreet(contact.otherAddress()));
        fields.add(getCity(contact.otherAddress()));
        fields.add(getState(contact.otherAddress()));
        fields.add(getCountry(contact.otherAddress()));
        fields.add(getPostalCode(contact.otherAddress()));
        fields.add(contact.birthday());
        fields.add(contact.spouseName());
        fields.add(safeJoin(contact.children()));
        fields.add(contact.personalNotes());
        fields.add(safeJoin(contact.categories()));
        fields.add(contact.createdDateTime());
        fields.add(contact.lastModifiedDateTime());
        fields.add(contact.source());
        return fields;
    }

    protected String[] getContactHeaders() {
        return new String[]{
                "ID", "DisplayName", "GivenName", "Surname", "MiddleName", "NickName", "Title", "Generation", "Initials", "FileAs",
                "YomiGivenName", "YomiSurname", "YomiCompanyName",
                "JobTitle", "CompanyName", "Department", "OfficeLocation", "Manager", "AssistantName", "Profession", "BusinessHomePage",
                "EmailAddresses", "BusinessPhones", "HomePhones", "MobilePhone", "IMAddresses",
                "BusinessStreet", "BusinessCity", "BusinessState", "BusinessCountry", "BusinessPostalCode",
                "HomeStreet", "HomeCity", "HomeState", "HomeCountry", "HomePostalCode",
                "OtherStreet", "OtherCity", "OtherState", "OtherCountry", "OtherPostalCode",
                "Birthday", "SpouseName", "Children", "PersonalNotes",
                "Categories", "CreatedDateTime", "LastModifiedDateTime", "Source"
        };
    }
}
