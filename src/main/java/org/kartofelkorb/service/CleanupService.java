package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.Operation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CleanupService {
    private final ContactCleaner cleaner;

    public CleanupService(ContactCleaner cleaner) {
        this.cleaner = cleaner;
    }

    public List<ContactResolution> performCleanup(List<Contact> contacts, List<ContactResolution> resolutions) {
        List<ContactResolution> output = new ArrayList<>();
        
        // 1. Process merged resolutions
        Set<String> resolvedContactIds = resolutions.stream()
                .map(r -> r.contact().id())
                .collect(Collectors.toSet());

        for (ContactResolution resolution : resolutions) {
            if (resolution.operation() == Operation.DELETE) {
                // Pass DELETE operations as-is
                output.add(resolution);
            } else if (resolution.operation() == Operation.UPDATE) {
                // Clean UP contacts with UPDATE operation
                Contact cleaned = cleaner.clean(resolution.contact());
                output.add(new ContactResolution(Operation.UPDATE, cleaned));
            }
        }

        // 2. Process concatenated contacts that are NOT part of the resolutions
        for (Contact contact : contacts) {
            if (!resolvedContactIds.contains(contact.id())) {
                Contact cleaned = cleaner.clean(contact);
                
                // Compare cleaned with original
                if (!contact.equals(cleaned)) {
                    // Contact was modified by cleanup
                    output.add(new ContactResolution(Operation.UPDATE, cleaned));
                }
            }
        }

        return output;
    }
}
