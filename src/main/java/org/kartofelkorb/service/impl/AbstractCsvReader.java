package org.kartofelkorb.service.impl;

import org.apache.commons.csv.CSVRecord;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.PhysicalAddress;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class AbstractCsvReader {

    protected String getSafeString(CSVRecord record, String column) {
        if (record.isMapped(column)) {
            String val = record.get(column);
            return (val == null || val.isEmpty()) ? null : val;
        }
        return null;
    }

    protected List<String> getSafeList(CSVRecord record, String column) {
        String val = getSafeString(record, column);
        if (val == null) return new ArrayList<>();
        return Arrays.asList(val.split(";"));
    }

    protected PhysicalAddress getSafeAddress(CSVRecord record, String prefix) {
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

    protected LocalDate getSafeLocalDate(CSVRecord record, String column) {
        String val = getSafeString(record, column);
        if (val == null) return null;
        try {
            return LocalDate.parse(val);
        } catch (Exception e) {
            return null;
        }
    }

    protected OffsetDateTime getSafeOffsetDateTime(CSVRecord record, String column) {
        String val = getSafeString(record, column);
        if (val == null) return null;
        try {
            return OffsetDateTime.parse(val);
        } catch (Exception e) {
            return null;
        }
    }

    protected Contact getSafeContact(CSVRecord record) {
        return Contact.builder()
                .id(getSafeString(record, "ID"))
                .displayName(getSafeString(record, "DisplayName"))
                .givenName(getSafeString(record, "GivenName"))
                .surname(getSafeString(record, "Surname"))
                .middleName(getSafeString(record, "MiddleName"))
                .nickName(getSafeString(record, "NickName"))
                .title(getSafeString(record, "Title"))
                .generation(getSafeString(record, "Generation"))
                .initials(getSafeString(record, "Initials"))
                .fileAs(getSafeString(record, "FileAs"))
                .yomiGivenName(getSafeString(record, "YomiGivenName"))
                .yomiSurname(getSafeString(record, "YomiSurname"))
                .yomiCompanyName(getSafeString(record, "YomiCompanyName"))
                .jobTitle(getSafeString(record, "JobTitle"))
                .companyName(getSafeString(record, "CompanyName"))
                .department(getSafeString(record, "Department"))
                .officeLocation(getSafeString(record, "OfficeLocation"))
                .manager(getSafeString(record, "Manager"))
                .assistantName(getSafeString(record, "AssistantName"))
                .profession(getSafeString(record, "Profession"))
                .businessHomePage(getSafeString(record, "BusinessHomePage"))
                .emailAddresses(getSafeList(record, "EmailAddresses"))
                .businessPhones(getSafeList(record, "BusinessPhones"))
                .homePhones(getSafeList(record, "HomePhones"))
                .mobilePhone(getSafeString(record, "MobilePhone"))
                .imAddresses(getSafeList(record, "IMAddresses"))
                .businessAddress(getSafeAddress(record, "Business"))
                .homeAddress(getSafeAddress(record, "Home"))
                .otherAddress(getSafeAddress(record, "Other"))
                .birthday(getSafeLocalDate(record, "Birthday"))
                .spouseName(getSafeString(record, "SpouseName"))
                .children(getSafeList(record, "Children"))
                .personalNotes(getSafeString(record, "PersonalNotes"))
                .categories(getSafeList(record, "Categories"))
                .createdDateTime(getSafeOffsetDateTime(record, "CreatedDateTime"))
                .lastModifiedDateTime(getSafeOffsetDateTime(record, "LastModifiedDateTime"))
                .source(getSafeString(record, "Source"))
                .build();
    }
}
