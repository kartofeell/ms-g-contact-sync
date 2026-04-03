package org.kartofelkorb.service.impl;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.Operation;
import org.kartofelkorb.model.PhysicalAddress;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class InteractiveDuplicateMerger {
    private final Scanner scanner;
    private final PrintStream out;

    public InteractiveDuplicateMerger(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in);
        this.out = out;
    }

    public List<ContactResolution> mergeDuplicates(List<DuplicateMatch> matches) {
        Map<Integer, List<DuplicateMatch>> groupedMatches = matches.stream()
                .collect(Collectors.groupingBy(DuplicateMatch::groupId));

        List<ContactResolution> resolutions = new ArrayList<>();

        for (Map.Entry<Integer, List<DuplicateMatch>> entry : groupedMatches.entrySet()) {
            int groupId = entry.getKey();
            List<DuplicateMatch> group = entry.getValue();

            if (group.size() < 2) {
                continue; // Nothing to merge
            }

            out.println("\n--- Merging Group " + groupId + " ---");
            out.println("Contains " + group.size() + " duplicate contacts.");

            List<Contact> contacts = group.stream().map(DuplicateMatch::contact).toList();

            try {
                Contact mergedContact = mergeContacts(contacts);
                
                // Construct resolutions
                // The first contact in the group gets UPDATE with the merged contact's properties (but keeps its original ID)
                Contact first = contacts.get(0);
                Contact updatedContact = mergedContact.toBuilder()
                        .id(first.id())
                        .source(first.source())
                        .build();
                
                resolutions.add(new ContactResolution(Operation.UPDATE, updatedContact));

                // All other contacts get DELETE
                for (int i = 1; i < contacts.size(); i++) {
                    resolutions.add(new ContactResolution(Operation.DELETE, contacts.get(i)));
                }

                out.println("Group " + groupId + " merged successfully.");

            } catch (CancellationException e) {
                out.println("Merge cancelled for Group " + groupId + ".");
            }
        }

        return resolutions;
    }

    private Contact mergeContacts(List<Contact> contacts) throws CancellationException {
        return Contact.builder()
                .displayName(resolveField("DisplayName", contacts, Contact::displayName))
                .givenName(resolveField("GivenName", contacts, Contact::givenName))
                .surname(resolveField("Surname", contacts, Contact::surname))
                .middleName(resolveField("MiddleName", contacts, Contact::middleName))
                .nickName(resolveField("NickName", contacts, Contact::nickName))
                .title(resolveField("Title", contacts, Contact::title))
                .generation(resolveField("Generation", contacts, Contact::generation))
                .initials(resolveField("Initials", contacts, Contact::initials))
                .fileAs(resolveField("FileAs", contacts, Contact::fileAs))
                .yomiGivenName(resolveField("YomiGivenName", contacts, Contact::yomiGivenName))
                .yomiSurname(resolveField("YomiSurname", contacts, Contact::yomiSurname))
                .yomiCompanyName(resolveField("YomiCompanyName", contacts, Contact::yomiCompanyName))
                .jobTitle(resolveField("JobTitle", contacts, Contact::jobTitle))
                .companyName(resolveField("CompanyName", contacts, Contact::companyName))
                .department(resolveField("Department", contacts, Contact::department))
                .officeLocation(resolveField("OfficeLocation", contacts, Contact::officeLocation))
                .manager(resolveField("Manager", contacts, Contact::manager))
                .assistantName(resolveField("AssistantName", contacts, Contact::assistantName))
                .profession(resolveField("Profession", contacts, Contact::profession))
                .businessHomePage(resolveField("BusinessHomePage", contacts, Contact::businessHomePage))
                .emailAddresses(mergeEmailAddresses(contacts))
                .businessPhones(resolveListField("BusinessPhones", contacts, Contact::businessPhones))
                .homePhones(resolveListField("HomePhones", contacts, Contact::homePhones))
                .mobilePhone(resolveField("MobilePhone", contacts, Contact::mobilePhone))
                .imAddresses(resolveListField("IMAddresses", contacts, Contact::imAddresses))
                .businessAddress(resolveAddress("BusinessAddress", contacts, Contact::businessAddress))
                .homeAddress(resolveAddress("HomeAddress", contacts, Contact::homeAddress))
                .otherAddress(resolveAddress("OtherAddress", contacts, Contact::otherAddress))
                .birthday(resolveField("Birthday", contacts, Contact::birthday))
                .spouseName(resolveField("SpouseName", contacts, Contact::spouseName))
                .children(resolveListField("Children", contacts, Contact::children))
                .personalNotes(resolveField("PersonalNotes", contacts, Contact::personalNotes))
                .categories(resolveListField("Categories", contacts, Contact::categories))
                .createdDateTime(contacts.get(0).createdDateTime())
                .lastModifiedDateTime(contacts.get(0).lastModifiedDateTime())
                .build();
    }

    private List<String> mergeEmailAddresses(List<Contact> contacts) {
        Set<String> uniqueEmails = new LinkedHashSet<>();
        Set<String> lowerCaseUnique = new HashSet<>();

        for (Contact contact : contacts) {
            List<String> emails = contact.emailAddresses();
            if (emails != null) {
                for (String email : emails) {
                    if (email != null && !email.isBlank()) {
                        String trimmed = email.trim();
                        String lower = trimmed.toLowerCase();
                        if (lowerCaseUnique.add(lower)) {
                            uniqueEmails.add(trimmed);
                        }
                    }
                }
            }
        }
        return new ArrayList<>(uniqueEmails);
    }

    private <T> T resolveField(String fieldName, List<Contact> contacts, Function<Contact, T> extractor) throws CancellationException {
        List<T> nonNullValues = contacts.stream()
                .map(extractor)
                .filter(Objects::nonNull)
                .filter(v -> {
                    if (v instanceof String) {
                        return !((String) v).isEmpty();
                    }
                    return true;
                })
                .distinct()
                .toList();

        if (nonNullValues.isEmpty()) {
            return null;
        }
        if (nonNullValues.size() == 1) {
            return nonNullValues.get(0);
        }

        return promptUser(fieldName, nonNullValues, contacts, extractor);
    }

    private List<String> resolveListField(String fieldName, List<Contact> contacts, Function<Contact, List<String>> extractor) throws CancellationException {
        List<List<String>> nonNullValues = contacts.stream()
                .map(extractor)
                .filter(Objects::nonNull)
                .filter(list -> !list.isEmpty())
                .distinct()
                .toList();

        if (nonNullValues.isEmpty()) {
            return new ArrayList<>();
        }
        if (nonNullValues.size() == 1) {
            return nonNullValues.get(0);
        }

        return promptUser(fieldName, nonNullValues, contacts, extractor);
    }

    private PhysicalAddress resolveAddress(String fieldName, List<Contact> contacts, Function<Contact, PhysicalAddress> extractor) throws CancellationException {
        List<PhysicalAddress> nonNullValues = contacts.stream()
                .map(extractor)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (nonNullValues.isEmpty()) {
            return null;
        }
        if (nonNullValues.size() == 1) {
            return nonNullValues.get(0);
        }

        return promptUser(fieldName, nonNullValues, contacts, extractor);
    }

    private <T> T promptUser(String fieldName, List<T> options, List<Contact> contacts, Function<Contact, T> extractor) throws CancellationException {
        out.println("Conflict in field: " + fieldName);
        for (int i = 0; i < options.size(); i++) {
            T optionValue = options.get(i);
            out.println("[" + (i + 1) + "] Value: \"" + optionValue + "\"");
            
            // Find contacts that have this specific value for this field
            List<Contact> contactsWithThisValue = contacts.stream()
                    .filter(c -> Objects.equals(extractor.apply(c), optionValue))
                    .toList();
            
            out.println("    Context from contact(s) with this value:");
            for (Contact c : contactsWithThisValue) {
                out.print("      - Name: " + (c.displayName() != null ? c.displayName() : (c.givenName() + " " + c.surname()).trim()));
                if (c.emailAddresses() != null && !c.emailAddresses().isEmpty()) {
                    out.print(", Emails: " + String.join(", ", c.emailAddresses()));
                }
                List<String> allPhones = new ArrayList<>();
                if (c.businessPhones() != null) allPhones.addAll(c.businessPhones());
                if (c.homePhones() != null) allPhones.addAll(c.homePhones());
                if (c.mobilePhone() != null) allPhones.add(c.mobilePhone());
                if (!allPhones.isEmpty()) {
                    out.print(", Phones: " + String.join(", ", allPhones));
                }
                out.println();
            }
        }
        out.println("[0] Cancel merge for this group");

        while (true) {
            out.print("Choose an option: ");
            String input = scanner.nextLine().trim();
            if (input.equals("0")) {
                throw new CancellationException();
            }
            try {
                int choice = Integer.parseInt(input);
                if (choice > 0 && choice <= options.size()) {
                    return options.get(choice - 1);
                }
            } catch (NumberFormatException ignored) {
            }
            out.println("Invalid choice. Please try again.");
        }
    }

    private static class CancellationException extends Exception {}
}
