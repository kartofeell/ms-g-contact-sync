package org.kartofelkorb.service.impl;

import org.junit.jupiter.api.Test;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.MatchReason;
import org.kartofelkorb.service.ContactMatcher;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultDuplicateFinderTest {

    private final DefaultDuplicateFinder finder = new DefaultDuplicateFinder(new ContactMatcher());

    private Contact createContact(String source, String id, String displayName, String givenName, String surname, List<String> phones, List<String> emails) {
        return Contact.builder()
                .id(id)
                .displayName(displayName)
                .givenName(givenName)
                .surname(surname)
                .emailAddresses(emails)
                .businessPhones(phones)
                .source(source)
                .build();
    }

    @Test
    void testNameMatch() {
        Contact c1 = createContact("Hotmail", "1", "John Doe", null, null, null, null);
        Contact c2 = createContact("Hotmail", "2", " john doe ", null, null, null, null);
        Contact c3 = createContact("Hotmail", "3", "Jane Doe", null, null, null, null);
        
        List<DuplicateMatch> matches = finder.findDuplicates(Arrays.asList(c1, c2, c3));
        
        assertEquals(2, matches.size());
        assertEquals(1, matches.get(0).groupId());
        assertTrue(matches.get(0).matchReasons().contains(MatchReason.NAME));
    }

    @Test
    void testNameMatchWithFirstAndLastName() {
        Contact c1 = createContact("Hotmail", "1", null, "John", "Doe", null, null);
        Contact c2 = createContact("Hotmail", "2", "johndoe", null, null, null, null);
        
        List<DuplicateMatch> matches = finder.findDuplicates(Arrays.asList(c1, c2));
        
        assertEquals(2, matches.size());
        assertTrue(matches.get(0).matchReasons().contains(MatchReason.NAME));
    }

    @Test
    void testPhoneMatchLast6Digits() {
        Contact c1 = createContact("Hotmail", "1", "A", null, null, Arrays.asList("+1 (555) 123-4567"), null);
        Contact c2 = createContact("Hotmail", "2", "B", null, null, Arrays.asList("999-234567"), null);
        
        List<DuplicateMatch> matches = finder.findDuplicates(Arrays.asList(c1, c2));
        
        assertEquals(2, matches.size());
        assertTrue(matches.get(0).matchReasons().contains(MatchReason.PHONE));
    }

    @Test
    void testPhoneMatchShortNumber() {
        Contact c1 = createContact("Hotmail", "1", "A", null, null, Arrays.asList("12345"), null);
        Contact c2 = createContact("Hotmail", "2", "B", null, null, Arrays.asList("12345"), null);
        
        List<DuplicateMatch> matches = finder.findDuplicates(Arrays.asList(c1, c2));
        
        assertEquals(2, matches.size());
        assertTrue(matches.get(0).matchReasons().contains(MatchReason.PHONE));
    }

    @Test
    void testEmailMatch() {
        Contact c1 = createContact("Hotmail", "1", "A", null, null, null, Arrays.asList("test@example.com"));
        Contact c2 = createContact("Hotmail", "2", "B", null, null, null, Arrays.asList(" TEST@example.com "));
        
        List<DuplicateMatch> matches = finder.findDuplicates(Arrays.asList(c1, c2));
        
        assertEquals(2, matches.size());
        assertTrue(matches.get(0).matchReasons().contains(MatchReason.EMAIL));
    }

    @Test
    void testNoMatch() {
        Contact c1 = createContact("Hotmail", "1", "John", null, null, Arrays.asList("123456"), Arrays.asList("a@b.com"));
        Contact c2 = createContact("Hotmail", "2", "Jane", null, null, Arrays.asList("654321"), Arrays.asList("c@d.com"));
        
        List<DuplicateMatch> matches = finder.findDuplicates(Arrays.asList(c1, c2));
        
        assertTrue(matches.isEmpty());
    }

    @Test
    void testMultipleGroupMatch() {
        Contact c1 = createContact("Hotmail", "1", "John Doe", null, null, null, null);
        Contact c2 = createContact("Hotmail", "2", "John Doe", null, null, null, null);
        Contact c3 = createContact("Hotmail", "3", "Jane Smith", null, null, null, null);
        Contact c4 = createContact("Hotmail", "4", "Jane Smith", null, null, null, null);

        List<DuplicateMatch> matches = finder.findDuplicates(Arrays.asList(c1, c2, c3, c4));
        
        assertEquals(4, matches.size());
        long groupCount = matches.stream().map(DuplicateMatch::groupId).distinct().count();
        assertEquals(2, groupCount);
    }

    @Test
    void testMultipleReasonsMatch() {
        Contact c1 = createContact("Hotmail", "1", "John Doe", null, null, Arrays.asList("12345678"), Arrays.asList("john@doe.com"));
        Contact c2 = createContact("Hotmail", "2", "John Doe", null, null, Arrays.asList("12345678"), Arrays.asList("john@doe.com"));
        
        List<DuplicateMatch> matches = finder.findDuplicates(Arrays.asList(c1, c2));
        
        assertEquals(2, matches.size());
        Set<MatchReason> reasons = matches.get(0).matchReasons();
        assertTrue(reasons.contains(MatchReason.NAME));
        assertTrue(reasons.contains(MatchReason.PHONE));
        assertTrue(reasons.contains(MatchReason.EMAIL));
    }

    @Test
    void testCrossSourceNoMatch() {
        Contact c1 = createContact("Hotmail", "1", "John Doe", null, null, null, null);
        Contact c2 = createContact("Gmail", "2", "John Doe", null, null, null, null);
        
        List<DuplicateMatch> matches = finder.findDuplicates(Arrays.asList(c1, c2));
        
        assertTrue(matches.isEmpty(), "Contacts from different sources should NOT be matched as duplicates");
    }
}
