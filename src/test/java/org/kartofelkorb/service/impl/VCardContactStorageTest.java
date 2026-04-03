package org.kartofelkorb.service.impl;

import ezvcard.Ezvcard;
import ezvcard.VCard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.PhysicalAddress;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VCardContactStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void testStoreVCard() throws IOException {
        Path vcardFile = tempDir.resolve("contacts.vcf");
        VCardContactStorage storage = new VCardContactStorage(vcardFile);

        Contact c = new Contact(
            "123", "John Doe", "John", "Doe", null, null, null, null, null, null, null, null, null,
            "Engineer", "Acme Corp", null, null, null, null, null, null,
            List.of("john@example.com"), List.of("+123456"), List.of("+987654"), "+111222", null,
            new PhysicalAddress("123 Work St", "Work City", "WA", "USA", "12345"),
            new PhysicalAddress("456 Home St", "Home City", "HA", "USA", "67890"),
            null,
            LocalDate.of(1990, 1, 1), null, null, "A note",
            null, OffsetDateTime.now(), OffsetDateTime.now(), "Test-Source"
        );

        storage.store(List.of(c));

        assertTrue(Files.exists(vcardFile));
        
        List<VCard> vcards = Ezvcard.parse(vcardFile).all();
        assertEquals(1, vcards.size());

        VCard vcard = vcards.get(0);
        
        assertEquals("123", vcard.getUid().getValue());
        assertEquals("John Doe", vcard.getFormattedName().getValue());
        assertEquals("John", vcard.getStructuredName().getGiven());
        assertEquals("Doe", vcard.getStructuredName().getFamily());
        
        assertEquals("Engineer", vcard.getTitles().get(0).getValue());
        assertEquals("Acme Corp", vcard.getOrganization().getValues().get(0));
        
        assertTrue(vcard.getEmails().stream().anyMatch(e -> e.getValue().equals("john@example.com")));
        
        assertTrue(vcard.getTelephoneNumbers().stream().anyMatch(t -> t.getText().equals("+123456")));
        assertTrue(vcard.getTelephoneNumbers().stream().anyMatch(t -> t.getText().equals("+987654")));
        assertTrue(vcard.getTelephoneNumbers().stream().anyMatch(t -> t.getText().equals("+111222")));

        assertTrue(vcard.getAddresses().stream().anyMatch(a -> "123 Work St".equals(a.getStreetAddress())));
        assertTrue(vcard.getAddresses().stream().anyMatch(a -> "456 Home St".equals(a.getStreetAddress())));

        assertNotNull(vcard.getBirthday());

        String note = vcard.getNotes().get(0).getValue();
        assertEquals("A note", note);
        assertFalse(note.contains("Source:"));
    }

    @Test
    void testStoreMultipleVCards() throws IOException {
        Path vcardFile = tempDir.resolve("multiple_contacts.vcf");
        VCardContactStorage storage = new VCardContactStorage(vcardFile);

        Contact c1 = new Contact(
            "1", "Contact One", "One", "Contact", null, null, null, null, null, null, null, null, null,
            null, null, null, null, null, null, null, null,
            List.of("one@example.com"), null, null, null, null,
            null, null, null, null, null, null, "Note One",
            null, OffsetDateTime.now(), OffsetDateTime.now(), "Source"
        );

        Contact c2 = new Contact(
            "2", "Contact Two", "Two", "Contact", null, null, null, null, null, null, null, null, null,
            null, null, null, null, null, null, null, null,
            List.of("two@example.com"), null, null, null, null,
            null, null, null, null, null, null, "Note Two",
            null, OffsetDateTime.now(), OffsetDateTime.now(), "Source"
        );

        storage.store(List.of(c1, c2));

        assertTrue(Files.exists(vcardFile));
        List<VCard> vcards = Ezvcard.parse(vcardFile).all();
        assertEquals(2, vcards.size());

        assertEquals("Contact One", vcards.get(0).getFormattedName().getValue());
        assertEquals("one@example.com", vcards.get(0).getEmails().get(0).getValue());

        assertEquals("Contact Two", vcards.get(1).getFormattedName().getValue());
        assertEquals("two@example.com", vcards.get(1).getEmails().get(0).getValue());
    }
}
