package org.kartofelkorb.service;

import org.junit.jupiter.api.Test;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.Operation;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CleanupServiceTest {

    private final ContactCleaner cleaner = new ContactCleaner();
    private final CleanupService cleanupService = new CleanupService(cleaner);

    @Test
    void testPerformCleanup() {
        Contact c1 = createContact("id1", "  John  "); // Will be modified by cleanup
        Contact c2 = createContact("id2", "Jane"); // Will NOT be modified
        Contact c3 = createContact("id3", "  Bob  "); // Handled in resolutions
        Contact c4 = createContact("id4", "Alice"); // Handled in resolutions, delete

        List<Contact> contacts = Arrays.asList(c1, c2, c3, c4);

        List<ContactResolution> resolutions = Arrays.asList(
                new ContactResolution(Operation.UPDATE, createContact("id3", "  Bob Merged  ")),
                new ContactResolution(Operation.DELETE, createContact("id4", "Alice"))
        );

        List<ContactResolution> output = cleanupService.performCleanup(contacts, resolutions);

        // Expected output:
        // - c1: UPDATE (modified from John -> John)
        // - c2: NOT IN OUTPUT (unmodified)
        // - c3 (resolution): UPDATE (cleaned Bob Merged)
        // - c4 (resolution): DELETE (kept as is)

        assertEquals(3, output.size());

        // Check resolutions are processed first
        ContactResolution outRes1 = output.get(0);
        assertEquals(Operation.UPDATE, outRes1.operation());
        assertEquals("id3", outRes1.contact().id());
        assertEquals("Bob Merged", outRes1.contact().displayName());

        ContactResolution outRes2 = output.get(1);
        assertEquals(Operation.DELETE, outRes2.operation());
        assertEquals("id4", outRes2.contact().id());

        // Check contacts processing
        ContactResolution outRes3 = output.get(2);
        assertEquals(Operation.UPDATE, outRes3.operation());
        assertEquals("id1", outRes3.contact().id());
        assertEquals("John", outRes3.contact().displayName());
    }

    private Contact createContact(String id, String displayName) {
        return new Contact(
                id, displayName, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), null, Collections.emptyList(),
                null, null, null, null, null, Collections.emptyList(), null, Collections.emptyList(),
                null, null, null
        );
    }
}
