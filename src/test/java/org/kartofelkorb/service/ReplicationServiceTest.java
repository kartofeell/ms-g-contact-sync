package org.kartofelkorb.service;

import org.junit.jupiter.api.Test;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.Operation;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReplicationServiceTest {

    @Test
    void testReplicateUnmatchedCreates() {
        Contact hotmailContact = createContact("h1", "John Doe", "Hotmail");
        Contact gmailContact = createContact("g1", "Jane Smith", "Gmail");

        List<Contact> contacts = Arrays.asList(hotmailContact, gmailContact);
        List<ContactResolution> resolutions = new ArrayList<>();

        ReplicationService service = new ReplicationService();
        List<ContactResolution> output = service.replicate(contacts, resolutions, new ByteArrayInputStream("".getBytes()), new PrintStream(new ByteArrayOutputStream()));

        // We expect to create Jane in Hotmail and John in Gmail
        assertEquals(2, output.size());
        
        boolean createdJohnInGmail = output.stream().anyMatch(r -> 
            r.operation() == Operation.CREATE && 
            "John Doe".equals(r.contact().displayName()) && 
            "Gmail".equals(r.contact().source()) &&
            r.contact().id() == null);
            
        boolean createdJaneInHotmail = output.stream().anyMatch(r -> 
            r.operation() == Operation.CREATE && 
            "Jane Smith".equals(r.contact().displayName()) && 
            "Hotmail".equals(r.contact().source()) &&
            r.contact().id() == null);

        assertTrue(createdJohnInGmail);
        assertTrue(createdJaneInHotmail);
    }

    @Test
    void testReplicateMatchIdenticalNoUpdates() {
        Contact hotmailContact = createContact("h1", "John Doe", "Hotmail");
        Contact gmailContact = createContact("g1", "John Doe", "Gmail");

        List<Contact> contacts = Arrays.asList(hotmailContact, gmailContact);
        List<ContactResolution> resolutions = new ArrayList<>(); // No updates

        ReplicationService service = new ReplicationService();
        List<ContactResolution> output = service.replicate(contacts, resolutions, new ByteArrayInputStream("".getBytes()), new PrintStream(new ByteArrayOutputStream()));

        // Since they match and have no updates, no operations should be emitted
        assertTrue(output.isEmpty());
    }

    @Test
    void testReplicateMatchIdenticalWithUpdate() {
        Contact hotmailContact = createContact("h1", "John Doe", "Hotmail");
        Contact gmailContact = createContact("g1", "John Doe", "Gmail");

        List<Contact> contacts = Arrays.asList(hotmailContact, gmailContact);
        List<ContactResolution> resolutions = Arrays.asList(
            new ContactResolution(Operation.UPDATE, hotmailContact) // e.g. trimmed
        );

        ReplicationService service = new ReplicationService();
        List<ContactResolution> output = service.replicate(contacts, resolutions, new ByteArrayInputStream("".getBytes()), new PrintStream(new ByteArrayOutputStream()));

        assertEquals(1, output.size());
        assertEquals(Operation.UPDATE, output.get(0).operation());
        assertEquals("h1", output.get(0).contact().id());
    }

    @Test
    void testReplicateDeletions() {
        Contact hotmailContact = createContact("h1", "John Doe", "Hotmail");
        Contact gmailContact = createContact("g1", "John Doe", "Gmail");

        List<Contact> contacts = Arrays.asList(hotmailContact, gmailContact);
        // H1 was deleted in cleanup
        List<ContactResolution> resolutions = Arrays.asList(
            new ContactResolution(Operation.DELETE, hotmailContact)
        );

        ReplicationService service = new ReplicationService();
        List<ContactResolution> output = service.replicate(contacts, resolutions, new ByteArrayInputStream("".getBytes()), new PrintStream(new ByteArrayOutputStream()));

        // We expect DELETE for both H1 and G1
        assertEquals(2, output.size());
        boolean deletedH1 = output.stream().anyMatch(r -> r.operation() == Operation.DELETE && "h1".equals(r.contact().id()));
        boolean deletedG1 = output.stream().anyMatch(r -> r.operation() == Operation.DELETE && "g1".equals(r.contact().id()));
        
        assertTrue(deletedH1);
        assertTrue(deletedG1);
    }

    private Contact createContact(String id, String displayName, String source) {
        return new Contact(
                id, displayName, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), null, Collections.emptyList(),
                null, null, null, null, null, Collections.emptyList(), null, Collections.emptyList(), null, null, source
        );
    }
}
