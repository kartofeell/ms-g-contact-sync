package org.kartofelkorb.service.impl;

import com.google.api.services.people.v1.PeopleService;
import com.google.api.services.people.v1.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kartofelkorb.model.Contact;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class GmailContactFetcherTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private PeopleService peopleService;

    private GmailContactFetcher fetcher;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        fetcher = new GmailContactFetcher(peopleService);
    }

    @Test
    void testFetchAll_SinglePage() throws IOException {
        Person mockPerson = new Person();
        mockPerson.setResourceName("people/123");
        
        Name name = new Name();
        name.setGivenName("John");
        name.setFamilyName("Doe");
        name.setDisplayName("John Doe");
        mockPerson.setNames(Collections.singletonList(name));

        EmailAddress email = new EmailAddress();
        email.setValue("john.doe@example.com");
        mockPerson.setEmailAddresses(Collections.singletonList(email));

        ListConnectionsResponse response = new ListConnectionsResponse();
        response.setConnections(Collections.singletonList(mockPerson));
        response.setNextPageToken(null);

        when(peopleService.people().connections()
                .list(anyString())
                .setPageSize(100)
                .setPersonFields(anyString())
                .setPageToken(null)
                .execute()).thenReturn(response);

        List<Contact> contacts = fetcher.fetchAll();

        assertEquals(1, contacts.size());
        Contact contact = contacts.get(0);
        assertEquals("people/123", contact.id());
        assertEquals("John Doe", contact.displayName());
        assertEquals("John", contact.givenName());
        assertEquals("Doe", contact.surname());
        assertEquals(1, contact.emailAddresses().size());
        assertEquals("john.doe@example.com", contact.emailAddresses().get(0));
    }

    @Test
    void testFetchAll_EmptyResponse() throws IOException {
        ListConnectionsResponse response = new ListConnectionsResponse();
        response.setConnections(null);
        response.setNextPageToken(null);

        when(peopleService.people().connections()
                .list(anyString())
                .setPageSize(100)
                .setPersonFields(anyString())
                .setPageToken(null)
                .execute()).thenReturn(response);

        List<Contact> contacts = fetcher.fetchAll();

        assertTrue(contacts.isEmpty());
    }
}
