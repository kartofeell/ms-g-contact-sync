package org.kartofelkorb.service.impl;

import com.microsoft.graph.models.ContactCollectionResponse;
import com.microsoft.graph.models.EmailAddress;
import com.microsoft.graph.models.PhysicalAddress;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import com.microsoft.graph.users.item.contacts.ContactsRequestBuilder;
import com.microsoft.kiota.RequestAdapter;
import com.microsoft.kiota.RequestInformation;
import com.microsoft.kiota.serialization.ParsableFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kartofelkorb.model.Contact;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HotmailContactFetcherTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private GraphServiceClient graphClient;

    private HotmailContactFetcher fetcher;

    private AutoCloseable mockitoCloseable;

    @BeforeEach
    void setUp() {
        mockitoCloseable = MockitoAnnotations.openMocks(this);
        fetcher = new HotmailContactFetcher(graphClient);
    }

    @AfterEach
    void releaseMocks() throws Exception {
        mockitoCloseable.close();
    }

    @Test
    void testFetchAllWithPaging() {
        // Mock Page 1
        com.microsoft.graph.models.Contact mc1 = new com.microsoft.graph.models.Contact();
        mc1.setId("1");
        mc1.setDisplayName("John Doe");

        ContactCollectionResponse response1 = new ContactCollectionResponse();
        response1.setValue(List.of(mc1));
        response1.setOdataNextLink("https://graph.microsoft.com/v1.0/me/contacts?$skip=1");
        
        // PageIterator v6 needs "value" in additionalData if it can't find it reflectively
        HashMap<String, Object> ad1 = new HashMap<>();
        ad1.put("value", List.of(mc1));
        response1.setAdditionalData(ad1);

        // Mock Page 2
        com.microsoft.graph.models.Contact mc2 = new com.microsoft.graph.models.Contact();
        mc2.setId("2");
        mc2.setDisplayName("Jane Smith");

        ContactCollectionResponse response2 = new ContactCollectionResponse();
        response2.setValue(List.of(mc2));
        response2.setOdataNextLink(null);
        
        HashMap<String, Object> ad2 = new HashMap<>();
        ad2.put("value", List.of(mc2));
        response2.setAdditionalData(ad2);

        // Initial request configuration capture to verify top=50
        ArgumentCaptor<Consumer<ContactsRequestBuilder.GetRequestConfiguration>> configCaptor = 
                ArgumentCaptor.forClass(Consumer.class);
        when(graphClient.me().contacts().get(configCaptor.capture())).thenReturn(response1);

        // Mock RequestAdapter for subsequent pages
        RequestAdapter requestAdapter = graphClient.getRequestAdapter();
        when(requestAdapter.send(any(RequestInformation.class), any(), any(ParsableFactory.class)))
                .thenReturn(response2);

        List<Contact> contacts = fetcher.fetchAll();

        // Verify total contacts
        assertEquals(2, contacts.size());
        assertEquals("1", contacts.get(0).id());
        assertEquals("2", contacts.get(1).id());

        // Verify top=50 in request configuration
        ContactsRequestBuilder.GetRequestConfiguration config = mock(ContactsRequestBuilder.GetRequestConfiguration.class);
        ContactsRequestBuilder.GetQueryParameters queryParams = mock(ContactsRequestBuilder.GetQueryParameters.class);
        config.queryParameters = queryParams;
        configCaptor.getValue().accept(config);
        assertEquals(50, queryParams.top);

        // Verify RequestAdapter was used to fetch the second page
        verify(requestAdapter).send(any(RequestInformation.class), any(), any(ParsableFactory.class));
    }

    @Test
    void testFetchAllMapping() {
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
        assertEquals(birthday.toLocalDate(), contact.birthday());
    }
}
