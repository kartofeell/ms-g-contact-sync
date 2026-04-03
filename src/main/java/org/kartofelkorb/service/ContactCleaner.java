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

        return new Contact(
                contact.id(),
                trimOrNull(contact.displayName()),
                trimOrNull(contact.givenName()),
                trimOrNull(contact.surname()),
                trimOrNull(contact.middleName()),
                trimOrNull(contact.nickName()),
                trimOrNull(contact.title()),
                trimOrNull(contact.generation()),
                trimOrNull(contact.initials()),
                trimOrNull(contact.fileAs()),
                trimOrNull(contact.yomiGivenName()),
                trimOrNull(contact.yomiSurname()),
                trimOrNull(contact.yomiCompanyName()),
                trimOrNull(contact.jobTitle()),
                trimOrNull(contact.companyName()),
                trimOrNull(contact.department()),
                trimOrNull(contact.officeLocation()),
                trimOrNull(contact.manager()),
                trimOrNull(contact.assistantName()),
                trimOrNull(contact.profession()),
                trimOrNull(contact.businessHomePage()),
                cleanList(contact.emailAddresses()),
                cleanList(contact.businessPhones()),
                cleanList(contact.homePhones()),
                trimOrNull(contact.mobilePhone()),
                cleanList(contact.imAddresses()),
                cleanAddress(contact.businessAddress()),
                cleanAddress(contact.homeAddress()),
                cleanAddress(contact.otherAddress()),
                contact.birthday(),
                trimOrNull(contact.spouseName()),
                cleanList(contact.children()),
                trimOrNull(contact.personalNotes()),
                cleanList(contact.categories()),
                contact.createdDateTime(),
                contact.lastModifiedDateTime(),
                trimOrNull(contact.source())
        );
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

        // if all fields become null/empty, should we return null?
        // for now, let's keep the structure but cleaned.
        return new PhysicalAddress(street, city, state, countryOrRegion, postalCode);
    }
}
