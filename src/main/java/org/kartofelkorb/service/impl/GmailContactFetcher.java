package org.kartofelkorb.service.impl;

import com.google.api.services.people.v1.PeopleService;
import com.google.api.services.people.v1.model.*;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.PhysicalAddress;
import org.kartofelkorb.service.ContactFetcher;

import java.io.IOException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GmailContactFetcher implements ContactFetcher {
    private final PeopleService peopleService;

    public GmailContactFetcher(PeopleService peopleService) {
        this.peopleService = peopleService;
    }

    @Override
    public List<Contact> fetchAll() {
        List<Contact> allContacts = new ArrayList<>();
        String pageToken = null;
        try {
            do {
                ListConnectionsResponse response = peopleService.people().connections()
                        .list("people/me")
                        .setPageSize(100)
                        .setPersonFields("names,nicknames,emailAddresses,phoneNumbers,addresses,organizations,biographies,birthdays,relations,imClients,memberships,metadata")
                        .setPageToken(pageToken)
                        .execute();

                List<Person> connections = response.getConnections();
                if (connections != null) {
                    for (Person person : connections) {
                        allContacts.add(mapToContact(person));
                    }
                }
                pageToken = response.getNextPageToken();
            } while (pageToken != null && !pageToken.isEmpty());
        } catch (IOException e) {
            throw new RuntimeException("Failed to fetch contacts from Google", e);
        }

        return allContacts;
    }

    private Contact mapToContact(Person person) {
        Name name = getFirst(person.getNames());
        Organization workOrg = getFirstOrganization(person.getOrganizations(), "work");
        Biography bio = getFirst(person.getBiographies());
        Birthday birthday = getFirst(person.getBirthdays());
        
        List<String> emails = extractValues(person.getEmailAddresses(), EmailAddress::getValue);
        
        List<String> businessPhones = extractPhones(person.getPhoneNumbers(), "work");
        List<String> homePhones = extractPhones(person.getPhoneNumbers(), "home");
        String mobilePhone = getFirstPhone(person.getPhoneNumbers(), "mobile");
        
        List<String> imAddresses = extractValues(person.getImClients(), ImClient::getUsername);

        PhysicalAddress businessAddress = extractAddress(person.getAddresses(), "work");
        PhysicalAddress homeAddress = extractAddress(person.getAddresses(), "home");
        PhysicalAddress otherAddress = extractAddress(person.getAddresses(), "other");

        String manager = extractRelation(person.getRelations(), "manager");
        String assistant = extractRelation(person.getRelations(), "assistant");
        String spouse = extractRelation(person.getRelations(), "spouse");
        List<String> children = extractRelations(person.getRelations(), "child");

        OffsetDateTime bdayTime = parseBirthday(birthday);
        OffsetDateTime updatedTime = null;
        if (person.getMetadata() != null && person.getMetadata().getSources() != null && !person.getMetadata().getSources().isEmpty()) {
            String timeStr = person.getMetadata().getSources().get(0).getUpdateTime();
            if (timeStr != null) {
                try {
                    updatedTime = OffsetDateTime.parse(timeStr);
                } catch (DateTimeParseException ignored) {}
            }
        }

        List<String> categories = new ArrayList<>();
        if (person.getMemberships() != null) {
            for (Membership m : person.getMemberships()) {
                if (m.getContactGroupMembership() != null) {
                    categories.add(m.getContactGroupMembership().getContactGroupId());
                }
            }
        }

        return new Contact(
                person.getResourceName(),
                name != null ? name.getDisplayName() : null,
                name != null ? name.getGivenName() : null,
                name != null ? name.getFamilyName() : null,
                name != null ? name.getMiddleName() : null,
                getFirstValue(person.getNicknames(), Nickname::getValue),
                name != null ? name.getHonorificPrefix() : null,
                name != null ? name.getHonorificSuffix() : null,
                null, // initials
                null, // fileAs
                name != null ? name.getPhoneticGivenName() : null,
                name != null ? name.getPhoneticFamilyName() : null,
                null, // yomiCompanyName
                workOrg != null ? workOrg.getTitle() : null,
                workOrg != null ? workOrg.getName() : null,
                workOrg != null ? workOrg.getDepartment() : null,
                workOrg != null ? workOrg.getLocation() : null,
                manager,
                assistant,
                null, // profession
                workOrg != null ? workOrg.getDomain() : null,
                emails,
                businessPhones,
                homePhones,
                mobilePhone,
                imAddresses,
                businessAddress,
                homeAddress,
                otherAddress,
                bdayTime,
                spouse,
                children,
                bio != null ? bio.getValue() : null,
                categories,
                null, // createdDateTime
                updatedTime
        );
    }

    private <T> T getFirst(List<T> list) {
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    private <T> String getFirstValue(List<T> list, java.util.function.Function<T, String> extractor) {
        if (list != null && !list.isEmpty()) {
            return extractor.apply(list.get(0));
        }
        return null;
    }

    private <T> List<String> extractValues(List<T> list, java.util.function.Function<T, String> extractor) {
        if (list == null) return Collections.emptyList();
        List<String> result = new ArrayList<>();
        for (T item : list) {
            String val = extractor.apply(item);
            if (val != null) result.add(val);
        }
        return result;
    }

    private Organization getFirstOrganization(List<Organization> orgs, String type) {
        if (orgs == null) return null;
        for (Organization org : orgs) {
            if (type.equals(org.getType())) {
                return org;
            }
        }
        return orgs.isEmpty() ? null : orgs.get(0);
    }

    private String getFirstPhone(List<PhoneNumber> phones, String type) {
        if (phones == null) return null;
        for (PhoneNumber phone : phones) {
            if (type.equals(phone.getType())) {
                return phone.getValue();
            }
        }
        return null;
    }

    private List<String> extractPhones(List<PhoneNumber> phones, String type) {
        if (phones == null) return Collections.emptyList();
        List<String> result = new ArrayList<>();
        for (PhoneNumber phone : phones) {
            if (type.equals(phone.getType()) && phone.getValue() != null) {
                result.add(phone.getValue());
            }
        }
        return result;
    }

    private PhysicalAddress extractAddress(List<Address> addresses, String type) {
        if (addresses == null) return null;
        for (Address addr : addresses) {
            if (type.equals(addr.getType())) {
                return new PhysicalAddress(
                        addr.getStreetAddress(),
                        addr.getCity(),
                        addr.getRegion(),
                        addr.getCountry(),
                        addr.getPostalCode()
                );
            }
        }
        return null;
    }

    private String extractRelation(List<Relation> relations, String type) {
        if (relations == null) return null;
        for (Relation rel : relations) {
            if (type.equals(rel.getType())) {
                return rel.getPerson();
            }
        }
        return null;
    }

    private List<String> extractRelations(List<Relation> relations, String type) {
        if (relations == null) return Collections.emptyList();
        List<String> result = new ArrayList<>();
        for (Relation rel : relations) {
            if (type.equals(rel.getType()) && rel.getPerson() != null) {
                result.add(rel.getPerson());
            }
        }
        return result;
    }

    private OffsetDateTime parseBirthday(Birthday birthday) {
        if (birthday == null || birthday.getDate() == null) return null;
        Date date = birthday.getDate();
        int year = date.getYear() != null ? date.getYear() : 1970;
        int month = date.getMonth() != null ? date.getMonth() : 1;
        int day = date.getDay() != null ? date.getDay() : 1;
        return LocalDate.of(year, month, day).atStartOfDay().atOffset(ZoneOffset.UTC);
    }
}
