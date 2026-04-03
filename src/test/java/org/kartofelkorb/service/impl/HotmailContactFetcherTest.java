package org.kartofelkorb.service.impl;

import com.microsoft.graph.models.ContactCollectionResponse;
import com.microsoft.graph.models.EmailAddress;
import com.microsoft.graph.models.PhysicalAddress;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofelkorb.model.Contact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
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
        com.microsoft.graph.models.Contact mc = new com.microsoft.graph.models.Contact();
        mc.setId("1");
        mc.setDisplayName("John Doe");
        mc.setJobTitle("Engineer");
        mc.setYomiGivenName("JohnYomi");
        
        EmailAddress email = new EmailAddress();
        email.setAddress("john@example.com");
        mc.setEmailAddresses(List.of(email));

        PhysicalAddress address = new PhysicalAddress();
        address.setStreet("Main St 1");
        address.setCity("New York");
        mc.setBusinessAddress(address);

        OffsetDateTime birthday = OffsetDateTime.now();
        mc.setBirthday(birthday);

        ContactCollectionResponse response = new ContactCollectionResponse();
        response.setValue(List.of(mc));

        // Use any() for the request configuration consumer
        when(graphClient.me().contacts().get(any(Consumer.class))).thenReturn(response);

        List<Contact> contacts = fetcher.fetchAll();

        assertEquals(1, contacts.size());
        Contact contact = contacts.get(0);
        assertEquals("1", contact.id());
        assertEquals("John Doe", contact.displayName());
        assertEquals("Engineer", contact.jobTitle());
        assertEquals("JohnYomi", contact.yomiGivenName());
        assertEquals(List.of("john@example.com"), contact.emailAddresses());
        assertEquals("Main St 1", contact.businessAddress().street());
        assertEquals("New York", contact.businessAddress().city());
        assertEquals(birthday, contact.birthday());
    }
}
