package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.PhysicalAddress;

import java.util.ArrayList;
import java.util.List;

public class ContactCleaner {

    public Contact clean(Contact contact) {
        if (contact == null) {
            return null;
        }

        return Contact.builder()
                .from(contact)
                .displayName(trimOrNull(contact.displayName()))
                .givenName(trimOrNull(contact.givenName()))
                .surname(trimOrNull(contact.surname()))
                .middleName(trimOrNull(contact.middleName()))
                .nickName(trimOrNull(contact.nickName()))
                .title(trimOrNull(contact.title()))
                .generation(trimOrNull(contact.generation()))
                .initials(trimOrNull(contact.initials()))
                .fileAs(trimOrNull(contact.fileAs()))
                .yomiGivenName(trimOrNull(contact.yomiGivenName()))
                .yomiSurname(trimOrNull(contact.yomiSurname()))
                .yomiCompanyName(trimOrNull(contact.yomiCompanyName()))
                .jobTitle(trimOrNull(contact.jobTitle()))
                .companyName(trimOrNull(contact.companyName()))
                .department(trimOrNull(contact.department()))
                .officeLocation(trimOrNull(contact.officeLocation()))
                .manager(trimOrNull(contact.manager()))
                .assistantName(trimOrNull(contact.assistantName()))
                .profession(trimOrNull(contact.profession()))
                .businessHomePage(trimOrNull(contact.businessHomePage()))
                .emailAddresses(cleanList(contact.emailAddresses()))
                .businessPhones(cleanList(contact.businessPhones()))
                .homePhones(cleanList(contact.homePhones()))
                .mobilePhone(trimOrNull(contact.mobilePhone()))
                .imAddresses(cleanList(contact.imAddresses()))
                .businessAddress(cleanAddress(contact.businessAddress()))
                .homeAddress(cleanAddress(contact.homeAddress()))
                .otherAddress(cleanAddress(contact.otherAddress()))
                .spouseName(trimOrNull(contact.spouseName()))
                .children(cleanList(contact.children()))
                .personalNotes(trimOrNull(contact.personalNotes()))
                .categories(cleanList(contact.categories()))
                .source(trimOrNull(contact.source()))
                .build();
    }

    private String trimOrNull(String str) {
        if (str == null) {
            return null;
        }
        String replaced = str.replace('\u00A0', ' ');
        String trimmed = replaced.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private List<String> cleanList(List<String> list) {
        if (list == null) {
            return new ArrayList<>();
        }
        List<String> cleanedList = new ArrayList<>();
        for (String item : list) {
            if (item != null) {
                String replaced = item.replace('\u00A0', ' ');
                String trimmed = replaced.trim();
                if (!trimmed.isEmpty()) {
                    cleanedList.add(trimmed);
                }
            }
        }
        return cleanedList;
    }

    private PhysicalAddress cleanAddress(PhysicalAddress address) {
        if (address == null) {
            return null;
        }

        String street = trimOrNull(address.street());
        String city = trimOrNull(address.city());
        String state = trimOrNull(address.state());
        String countryOrRegion = trimOrNull(address.countryOrRegion());
        String postalCode = trimOrNull(address.postalCode());

        return new PhysicalAddress(street, city, state, countryOrRegion, postalCode);
    }
}
