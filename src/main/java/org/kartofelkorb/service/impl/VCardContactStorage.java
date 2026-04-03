package org.kartofelkorb.service.impl;

import ezvcard.Ezvcard;
import ezvcard.VCard;
import ezvcard.VCardVersion;
import ezvcard.parameter.AddressType;
import ezvcard.parameter.TelephoneType;
import ezvcard.property.Address;
import ezvcard.property.Birthday;
import ezvcard.property.Email;
import ezvcard.property.FormattedName;
import ezvcard.property.Note;
import ezvcard.property.Organization;
import ezvcard.property.StructuredName;
import ezvcard.property.Telephone;
import ezvcard.property.Title;
import ezvcard.property.Uid;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.PhysicalAddress;
import org.kartofelkorb.service.ContactStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class VCardContactStorage implements ContactStorage {

    private final Path storagePath;

    public VCardContactStorage(Path storagePath) {
        this.storagePath = storagePath;
    }

    @Override
    public void store(List<Contact> contacts) throws IOException {
        List<VCard> vcards = contacts.stream().map(this::mapToVCard).collect(Collectors.toList());
        if (storagePath.getParent() != null) {
            java.nio.file.Files.createDirectories(storagePath.getParent());
        }
        try (java.io.Writer writer = java.nio.file.Files.newBufferedWriter(storagePath)) {
            Ezvcard.write(vcards).version(VCardVersion.V3_0).go(writer);
        }
    }

    private VCard mapToVCard(Contact contact) {
        VCard vcard = new VCard();

        if (contact.id() != null && !contact.id().isBlank()) {
            vcard.setUid(new Uid(contact.id()));
        }

        if (contact.displayName() != null && !contact.displayName().isBlank()) {
            vcard.setFormattedName(new FormattedName(contact.displayName()));
        } else {
            vcard.setFormattedName(new FormattedName(""));
        }

        StructuredName n = new StructuredName();
        if (contact.givenName() != null) n.setGiven(contact.givenName());
        if (contact.surname() != null) n.setFamily(contact.surname());
        if (contact.middleName() != null) n.getAdditionalNames().add(contact.middleName());
        if (contact.title() != null) n.getPrefixes().add(contact.title());
        vcard.setStructuredName(n);

        if (contact.emailAddresses() != null) {
            for (String email : contact.emailAddresses()) {
                if (email != null && !email.isBlank()) {
                    vcard.addEmail(new Email(email));
                }
            }
        }

        if (contact.businessPhones() != null) {
            for (String phone : contact.businessPhones()) {
                if (phone != null && !phone.isBlank()) {
                    Telephone tel = new Telephone(phone);
                    tel.getTypes().add(TelephoneType.WORK);
                    vcard.addTelephoneNumber(tel);
                }
            }
        }
        if (contact.homePhones() != null) {
            for (String phone : contact.homePhones()) {
                if (phone != null && !phone.isBlank()) {
                    Telephone tel = new Telephone(phone);
                    tel.getTypes().add(TelephoneType.HOME);
                    vcard.addTelephoneNumber(tel);
                }
            }
        }
        if (contact.mobilePhone() != null && !contact.mobilePhone().isBlank()) {
            Telephone tel = new Telephone(contact.mobilePhone());
            tel.getTypes().add(TelephoneType.CELL);
            vcard.addTelephoneNumber(tel);
        }

        if (contact.businessAddress() != null) {
            Address adr = mapAddress(contact.businessAddress());
            adr.getTypes().add(AddressType.WORK);
            vcard.addAddress(adr);
        }
        if (contact.homeAddress() != null) {
            Address adr = mapAddress(contact.homeAddress());
            adr.getTypes().add(AddressType.HOME);
            vcard.addAddress(adr);
        }
        if (contact.otherAddress() != null) {
            Address adr = mapAddress(contact.otherAddress());
            vcard.addAddress(adr);
        }

        if (contact.companyName() != null && !contact.companyName().isBlank()) {
            Organization org = new Organization();
            org.getValues().add(contact.companyName());
            if (contact.department() != null && !contact.department().isBlank()) {
                org.getValues().add(contact.department());
            }
            vcard.setOrganization(org);
        }

        if (contact.jobTitle() != null && !contact.jobTitle().isBlank()) {
            vcard.addTitle(new Title(contact.jobTitle()));
        }

        if (contact.birthday() != null) {
            vcard.setBirthday(new Birthday(contact.birthday()));
        }

        if (contact.personalNotes() != null && !contact.personalNotes().isBlank()) {
            vcard.addNote(new Note(contact.personalNotes()));
        }

        return vcard;
    }

    private Address mapAddress(PhysicalAddress source) {
        Address dest = new Address();
        if (source.street() != null) dest.setStreetAddress(source.street());
        if (source.city() != null) dest.setLocality(source.city());
        if (source.state() != null) dest.setRegion(source.state());
        if (source.postalCode() != null) dest.setPostalCode(source.postalCode());
        if (source.countryOrRegion() != null) dest.setCountry(source.countryOrRegion());
        return dest;
    }
}
