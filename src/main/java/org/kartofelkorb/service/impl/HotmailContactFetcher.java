package org.kartofelkorb.service.impl;

import com.microsoft.graph.models.EmailAddress;
import com.microsoft.graph.models.ContactCollectionResponse;
import com.microsoft.graph.models.PhysicalAddress;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.ContactFetcher;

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
        ContactCollectionResponse response = graphClient.me().contacts().get(requestConfiguration -> {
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

        return response.getValue().stream()
                .map(this::mapToContact)
                .collect(Collectors.toList());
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
                formatAddress(mc.getBusinessAddress()),
                formatAddress(mc.getHomeAddress()),
                formatAddress(mc.getOtherAddress()),
                mc.getBirthday(),
                mc.getSpouseName(),
                mc.getChildren() != null ? mc.getChildren() : Collections.emptyList(),
                mc.getPersonalNotes(),
                mc.getCategories() != null ? mc.getCategories() : Collections.emptyList(),
                mc.getCreatedDateTime(),
                mc.getLastModifiedDateTime()
        );
    }

    private String formatAddress(PhysicalAddress address) {
        if (address == null) return null;
        StringBuilder sb = new StringBuilder();
        if (address.getStreet() != null) sb.append(address.getStreet()).append(", ");
        if (address.getCity() != null) sb.append(address.getCity()).append(", ");
        if (address.getState() != null) sb.append(address.getState()).append(", ");
        if (address.getCountryOrRegion() != null) sb.append(address.getCountryOrRegion()).append(", ");
        if (address.getPostalCode() != null) sb.append(address.getPostalCode());
        String result = sb.toString().trim();
        if (result.endsWith(",")) result = result.substring(0, result.length() - 1);
        return result.isEmpty() ? null : result;
    }
}
