package org.kartofeell.service.impl;

import com.microsoft.graph.models.EmailAddress;
import com.microsoft.graph.models.ContactCollectionResponse;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofeell.model.Contact;
import org.kartofeell.service.ContactFetcher;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class HotmailContactFetcher implements ContactFetcher {
    private final GraphServiceClient graphClient;

    public HotmailContactFetcher(GraphServiceClient graphClient) {
        this.graphClient = graphClient;
    }

    @Override
    public List<Contact> fetchAll() {
        ContactCollectionResponse response = graphClient.me().contacts().get();
        if (response == null || response.getValue() == null) {
            return Collections.emptyList();
        }

        return response.getValue().stream()
                .map(this::mapToContact)
                .collect(Collectors.toList());
    }

    private Contact mapToContact(com.microsoft.graph.models.Contact microsoftContact) {
        List<String> emails = microsoftContact.getEmailAddresses() != null ?
                microsoftContact.getEmailAddresses().stream()
                        .map(EmailAddress::getAddress)
                        .collect(Collectors.toList()) : Collections.emptyList();

        List<String> phones = microsoftContact.getBusinessPhones() != null ?
                microsoftContact.getBusinessPhones() : Collections.emptyList();

        return new Contact(
                microsoftContact.getId(),
                microsoftContact.getDisplayName(),
                microsoftContact.getGivenName(),
                microsoftContact.getSurname(),
                emails,
                phones
        );
    }
}
