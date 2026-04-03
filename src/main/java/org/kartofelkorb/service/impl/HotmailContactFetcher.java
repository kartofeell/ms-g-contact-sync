package org.kartofelkorb.service.impl;

import com.microsoft.graph.core.tasks.PageIterator;
import com.microsoft.graph.models.EmailAddress;
import com.microsoft.graph.models.ContactCollectionResponse;
import com.microsoft.graph.models.PhysicalAddress;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.ContactFetcher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class HotmailContactFetcher implements ContactFetcher {
    public static final int PAGE_SIZE = 50;
    private final GraphServiceClient graphClient;

    public HotmailContactFetcher(GraphServiceClient graphClient) {
        this.graphClient = graphClient;
    }

    @Override
    public List<Contact> fetchAll() {
        ContactCollectionResponse response = graphClient.me().contacts().get(requestConfiguration -> {
            requestConfiguration.queryParameters.top = PAGE_SIZE;
            requestConfiguration.queryParameters.select = new String[] {
                "id", "displayName", "givenName", "surname", "middleName", "nickName", "title", "generation", "initials", "fileAs",
                "yomiGivenName", "yomiSurname", "yomiCompanyName",
                "jobTitle", "companyName", "department", "officeLocation", "manager", "assistantName", "profession", "businessHomePage",
                "emailAddresses", "businessPhones", "homePhones", "mobilePhone", "imAddresses",
                "businessAddress", "homeAddress", "otherAddress",
                "birthday", "spouseName", "children", "personalNotes",
                "categories", "createdDateTime", "lastModifiedDateTime"
            };
        });

        if (response == null || response.getValue() == null) {
            return Collections.emptyList();
        }

        List<Contact> allContacts = new ArrayList<>();
        try {
            PageIterator<com.microsoft.graph.models.Contact, ContactCollectionResponse> pageIterator =
                    new PageIterator.Builder<com.microsoft.graph.models.Contact, ContactCollectionResponse>()
                            .client(graphClient)
                            .collectionPage(response)
                            .collectionPageFactory(ContactCollectionResponse::createFromDiscriminatorValue)
                            .processPageItemCallback(mc -> {
                                allContacts.add(mapToContact(mc));
                                return true;
                            })
                            .build();

            pageIterator.iterate();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to iterate contacts", e);
        }

        return allContacts;
    }

    private Contact mapToContact(com.microsoft.graph.models.Contact mc) {
        List<String> emails = mc.getEmailAddresses() != null ?
                mc.getEmailAddresses().stream()
                        .map(EmailAddress::getAddress)
                        .collect(Collectors.toList()) : Collections.emptyList();

        return new Contact(
                mc.getId(),
                mc.getDisplayName(),
                mc.getGivenName(),
                mc.getSurname(),
                mc.getMiddleName(),
                mc.getNickName(),
                mc.getTitle(),
                mc.getGeneration(),
                mc.getInitials(),
                mc.getFileAs(),
                mc.getYomiGivenName(),
                mc.getYomiSurname(),
                mc.getYomiCompanyName(),
                mc.getJobTitle(),
                mc.getCompanyName(),
                mc.getDepartment(),
                mc.getOfficeLocation(),
                mc.getManager(),
                mc.getAssistantName(),
                mc.getProfession(),
                mc.getBusinessHomePage(),
                emails,
                mc.getBusinessPhones() != null ? mc.getBusinessPhones() : Collections.emptyList(),
                mc.getHomePhones() != null ? mc.getHomePhones() : Collections.emptyList(),
                mc.getMobilePhone(),
                mc.getImAddresses() != null ? mc.getImAddresses() : Collections.emptyList(),
                mapAddress(mc.getBusinessAddress()),
                mapAddress(mc.getHomeAddress()),
                mapAddress(mc.getOtherAddress()),
                mc.getBirthday() != null ? mc.getBirthday().toLocalDate() : null,
                mc.getSpouseName(),
                mc.getChildren() != null ? mc.getChildren() : Collections.emptyList(),
                mc.getPersonalNotes(),
                mc.getCategories() != null ? mc.getCategories() : Collections.emptyList(),
                mc.getCreatedDateTime(),
                mc.getLastModifiedDateTime(),
                "Hotmail" // source
        );
    }

    private org.kartofelkorb.model.PhysicalAddress mapAddress(PhysicalAddress address) {
        if (address == null) return null;
        return new org.kartofelkorb.model.PhysicalAddress(
                address.getStreet(),
                address.getCity(),
                address.getState(),
                address.getCountryOrRegion(),
                address.getPostalCode()
        );
    }
}
