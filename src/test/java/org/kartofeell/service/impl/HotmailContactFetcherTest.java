package org.kartofeell.service.impl;

import com.microsoft.graph.models.ContactCollectionResponse;
import com.microsoft.graph.models.EmailAddress;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofeell.model.Contact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class HotmailContactFetcherTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private GraphServiceClient graphClient;

    private HotmailContactFetcher fetcher;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        fetcher = new HotmailContactFetcher(graphClient);
    }

    @Test
    void testFetchAll() {
        com.microsoft.graph.models.Contact microsoftContact = new com.microsoft.graph.models.Contact();
        microsoftContact.setId("1");
        microsoftContact.setDisplayName("John Doe");
        microsoftContact.setGivenName("John");
        microsoftContact.setSurname("Doe");

        EmailAddress email = new EmailAddress();
        email.setAddress("john@example.com");
        microsoftContact.setEmailAddresses(List.of(email));
        microsoftContact.setBusinessPhones(List.of("123-456-789"));

        ContactCollectionResponse response = new ContactCollectionResponse();
        response.setValue(List.of(microsoftContact));

        // Stub the fluent call chain: graphClient.me().contacts().get()
        when(graphClient.me().contacts().get()).thenReturn(response);

        List<Contact> contacts = fetcher.fetchAll();

        assertEquals(1, contacts.size());
        Contact contact = contacts.get(0);
        assertEquals("1", contact.id());
        assertEquals("John Doe", contact.displayName());
        assertEquals(List.of("john@example.com"), contact.emailAddresses());
        assertEquals(List.of("123-456-789"), contact.phoneNumbers());
    }
}
