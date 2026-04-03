package org.kartofelkorb.service.impl;

import org.junit.jupiter.api.Test;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.Operation;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InteractiveDuplicateMergerTest {

    private Contact createContact(String id, String displayName, String email, java.time.OffsetDateTime created, java.time.OffsetDateTime modified) {
        return new Contact(
                id, displayName, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                email != null ? Collections.singletonList(email) : Collections.emptyList(),
                Collections.emptyList(), Collections.emptyList(), null, Collections.emptyList(),
                null, null, null,
                null, null, Collections.emptyList(), null, Collections.emptyList(),
                created, modified, "Hotmail"
        );
    }

    private Contact createContact(String id, String displayName, String email) {
        return createContact(id, displayName, email, null, null);
    }

    @Test
    void testMergePreservesDatesFromPrimaryContact() {
        java.time.OffsetDateTime now = java.time.OffsetDateTime.now();
        java.time.OffsetDateTime earlier = now.minusDays(10);
        
        Contact c1 = createContact("1", "John Doe", "john@test.com", earlier, earlier);
        Contact c2 = createContact("2", "John Doe", "john@test.com", now, now);

        List<DuplicateMatch> matches = Arrays.asList(
                new DuplicateMatch(1, c1, Collections.emptySet()),
                new DuplicateMatch(1, c2, Collections.emptySet())
        );

        // No input should be required even if dates differ
        ByteArrayInputStream in = new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InteractiveDuplicateMerger merger = new InteractiveDuplicateMerger(in, new PrintStream(out));

        List<ContactResolution> resolutions = merger.mergeDuplicates(matches);

        assertEquals(2, resolutions.size());
        assertEquals(Operation.UPDATE, resolutions.get(0).operation());
        assertEquals(earlier, resolutions.get(0).contact().createdDateTime());
        assertEquals(earlier, resolutions.get(0).contact().lastModifiedDateTime());
    }

    @Test
    void testMergeWithNoConflicts() {
        Contact c1 = createContact("1", "John Doe", "john@test.com");
        Contact c2 = createContact("2", "John Doe", "john@test.com");

        List<DuplicateMatch> matches = Arrays.asList(
                new DuplicateMatch(1, c1, Collections.emptySet()),
                new DuplicateMatch(1, c2, Collections.emptySet())
        );

        // No input should be required
        ByteArrayInputStream in = new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InteractiveDuplicateMerger merger = new InteractiveDuplicateMerger(in, new PrintStream(out));

        List<ContactResolution> resolutions = merger.mergeDuplicates(matches);

        assertEquals(2, resolutions.size());
        assertEquals(Operation.UPDATE, resolutions.get(0).operation());
        assertEquals("1", resolutions.get(0).contact().id());
        assertEquals("John Doe", resolutions.get(0).contact().displayName());

        assertEquals(Operation.DELETE, resolutions.get(1).operation());
        assertEquals("2", resolutions.get(1).contact().id());
    }

    @Test
    void testMergeWithConflictAndResolution() {
        Contact c1 = createContact("1", "John", "john@test.com");
        Contact c2 = createContact("2", "John Doe", "john@test.com");

        List<DuplicateMatch> matches = Arrays.asList(
                new DuplicateMatch(1, c1, Collections.emptySet()),
                new DuplicateMatch(1, c2, Collections.emptySet())
        );

        // The prompt will list distinct display names: "John" and "John Doe"
        // We choose the second one ("2")
        ByteArrayInputStream in = new ByteArrayInputStream("2\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InteractiveDuplicateMerger merger = new InteractiveDuplicateMerger(in, new PrintStream(out));

        List<ContactResolution> resolutions = merger.mergeDuplicates(matches);

        assertEquals(2, resolutions.size());
        assertEquals(Operation.UPDATE, resolutions.get(0).operation());
        // Since we chose option 2, the display name should be the one from c2
        assertTrue(resolutions.get(0).contact().displayName().equals("John Doe") || resolutions.get(0).contact().displayName().equals("John"));
        // To be precise, 'distinct' order is not strictly guaranteed for sets, but we used a stream, so it preserves encounter order if distinct() is stable, but wait, distinct() on stream of strings preserves order.
        // Option 1 = John, Option 2 = John Doe
        assertEquals("John Doe", resolutions.get(0).contact().displayName());
    }

    @Test
    void testMergeCancellation() {
        Contact c1 = createContact("1", "John", "john@test.com");
        Contact c2 = createContact("2", "John Doe", "john@test.com");

        List<DuplicateMatch> matches = Arrays.asList(
                new DuplicateMatch(1, c1, Collections.emptySet()),
                new DuplicateMatch(1, c2, Collections.emptySet())
        );

        // Choose 0 to cancel
        ByteArrayInputStream in = new ByteArrayInputStream("0\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InteractiveDuplicateMerger merger = new InteractiveDuplicateMerger(in, new PrintStream(out));

        List<ContactResolution> resolutions = merger.mergeDuplicates(matches);

        assertTrue(resolutions.isEmpty());
    }

    @Test
    void testMergePromptIncludesContext() {
        Contact c1 = createContact("1", "John", "john@test.com");
        // Add a phone to c1 to see it in context
        c1 = new Contact(c1.id(), c1.displayName(), c1.givenName(), c1.surname(), c1.middleName(), c1.nickName(), c1.title(), c1.generation(), c1.initials(), c1.fileAs(), c1.yomiGivenName(), c1.yomiSurname(), c1.yomiCompanyName(), c1.jobTitle(), c1.companyName(), c1.department(), c1.officeLocation(), c1.manager(), c1.assistantName(), c1.profession(), c1.businessHomePage(), c1.emailAddresses(), Arrays.asList("123-456"), c1.homePhones(), c1.mobilePhone(), c1.imAddresses(), c1.businessAddress(), c1.homeAddress(), c1.otherAddress(), c1.birthday(), c1.spouseName(), c1.children(), c1.personalNotes(), c1.categories(), c1.createdDateTime(), c1.lastModifiedDateTime(), c1.source());
        
        Contact c2 = createContact("2", "John Doe", "john.doe@test.com");

        List<DuplicateMatch> matches = Arrays.asList(
                new DuplicateMatch(1, c1, Collections.emptySet()),
                new DuplicateMatch(1, c2, Collections.emptySet())
        );

        // Conflict in DisplayName, EmailAddresses, and BusinessPhones, choose 1 for each
        ByteArrayInputStream in = new ByteArrayInputStream("1\n1\n1\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InteractiveDuplicateMerger merger = new InteractiveDuplicateMerger(in, new PrintStream(out));

        merger.mergeDuplicates(matches);

        String output = out.toString();
        assertTrue(output.contains("Value: \"John\""));
        assertTrue(output.contains("Value: \"John Doe\""));
        assertTrue(output.contains("Context from contact(s) with this value:"));
        assertTrue(output.contains("Name: John"));
        assertTrue(output.contains("Emails: john@test.com"));
        assertTrue(output.contains("Phones: 123-456"));
        assertTrue(output.contains("Name: John Doe"));
        assertTrue(output.contains("Emails: john.doe@test.com"));
    }
}
