package org.kartofelkorb.service;

import org.junit.jupiter.api.Test;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.PhysicalAddress;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ContactCleanerTest {

    private final ContactCleaner cleaner = new ContactCleaner();

    @Test
    void testCleanStrings() {
        Contact contact = new Contact(
                "id1", "  Display Name  ", " Given ", "Surname ", " Middle  ", null, null, null, null, null,
                null, null, null, "  Job  ", " Company ", null, null, null, null, null, null,
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), " 123 ", Collections.emptyList(),
                null, null, null, null, " Spouse ", Collections.emptyList(), " Notes ", Collections.emptyList(),
                null, null, " Source "
        );

        Contact cleaned = cleaner.clean(contact);

        assertEquals("Display Name", cleaned.displayName());
        assertEquals("Given", cleaned.givenName());
        assertEquals("Surname", cleaned.surname());
        assertEquals("Middle", cleaned.middleName());
        assertEquals("Job", cleaned.jobTitle());
        assertEquals("Company", cleaned.companyName());
        assertEquals("123", cleaned.mobilePhone());
        assertEquals("Spouse", cleaned.spouseName());
        assertEquals("Notes", cleaned.personalNotes());
        assertEquals("Source", cleaned.source());
        assertNull(cleaned.nickName());
    }

    @Test
    void testCleanLists() {
        Contact contact = createEmptyContact().withSource("test");
        Contact withLists = new Contact(
                "id1", null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                Arrays.asList(" email1@test.com ", "  ", "email2@test.com"),
                Arrays.asList(" 111 ", null, "222"),
                Collections.emptyList(), null, Collections.emptyList(),
                null, null, null, null, null, Collections.emptyList(), null, Collections.emptyList(),
                null, null, null
        );

        Contact cleaned = cleaner.clean(withLists);

        assertEquals(Arrays.asList("email1@test.com", "email2@test.com"), cleaned.emailAddresses());
        assertEquals(Arrays.asList("111", "222"), cleaned.businessPhones());
        assertTrue(cleaned.homePhones().isEmpty());
    }

    @Test
    void testCleanAddress() {
        PhysicalAddress address = new PhysicalAddress(" Street 1 ", " City ", "  State  ", " Country ", " 12345 ");
        Contact contact = createEmptyContact();
        Contact withAddress = new Contact(
                "id1", null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), null, Collections.emptyList(),
                address, null, null, null, null, Collections.emptyList(), null, Collections.emptyList(),
                null, null, null
        );

        Contact cleaned = cleaner.clean(withAddress);

        assertNotNull(cleaned.businessAddress());
        assertEquals("Street 1", cleaned.businessAddress().street());
        assertEquals("City", cleaned.businessAddress().city());
        assertEquals("State", cleaned.businessAddress().state());
        assertEquals("Country", cleaned.businessAddress().countryOrRegion());
        assertEquals("12345", cleaned.businessAddress().postalCode());
    }

    @Test
    void testReplaceNonBreakingSpaces() {
        String withNBSP = "John\u00A0Doe"; // John&nbsp;Doe
        Contact contact = createEmptyContact().withDisplayName(withNBSP);
        
        Contact cleaned = cleaner.clean(contact);
        
        assertEquals("John Doe", cleaned.displayName());
        assertFalse(cleaned.displayName().contains("\u00A0"));
        assertTrue(cleaned.displayName().contains(" "));
    }

    private Contact createEmptyContact() {
        return new Contact(
                "id", null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), null, Collections.emptyList(),
                null, null, null, null, null, Collections.emptyList(), null, Collections.emptyList(),
                null, null, null
        );
    }
}
