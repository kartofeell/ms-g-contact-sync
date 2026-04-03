package org.kartofelkorb.service.impl;

import com.microsoft.graph.models.EmailAddress;
import com.microsoft.graph.models.PhysicalAddress;
import org.kartofelkorb.model.Contact;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GraphModelMapper {

    public com.microsoft.graph.models.Contact map(Contact contact) {
        com.microsoft.graph.models.Contact graphContact = new com.microsoft.graph.models.Contact();

        if (contact.givenName() != null) graphContact.setGivenName(contact.givenName());
        if (contact.surname() != null) graphContact.setSurname(contact.surname());
        if (contact.middleName() != null) graphContact.setMiddleName(contact.middleName());
        if (contact.nickName() != null) graphContact.setNickName(contact.nickName());
        if (contact.title() != null) graphContact.setTitle(contact.title());
        if (contact.generation() != null) graphContact.setGeneration(contact.generation());
        if (contact.initials() != null) graphContact.setInitials(contact.initials());
        if (contact.fileAs() != null) graphContact.setFileAs(contact.fileAs());
        if (contact.yomiGivenName() != null) graphContact.setYomiGivenName(contact.yomiGivenName());
        if (contact.yomiSurname() != null) graphContact.setYomiSurname(contact.yomiSurname());
        if (contact.yomiCompanyName() != null) graphContact.setYomiCompanyName(contact.yomiCompanyName());
        if (contact.jobTitle() != null) graphContact.setJobTitle(contact.jobTitle());
        if (contact.companyName() != null) graphContact.setCompanyName(contact.companyName());
        if (contact.department() != null) graphContact.setDepartment(contact.department());
        if (contact.officeLocation() != null) graphContact.setOfficeLocation(contact.officeLocation());
        if (contact.manager() != null) graphContact.setManager(contact.manager());
        if (contact.assistantName() != null) graphContact.setAssistantName(contact.assistantName());
        if (contact.profession() != null) graphContact.setProfession(contact.profession());
        if (contact.businessHomePage() != null) graphContact.setBusinessHomePage(contact.businessHomePage());

        if (contact.emailAddresses() != null && !contact.emailAddresses().isEmpty()) {
            List<com.microsoft.graph.models.EmailAddress> emails = new ArrayList<>();
            for (String email : contact.emailAddresses()) {
                com.microsoft.graph.models.EmailAddress ea = new com.microsoft.graph.models.EmailAddress();
                ea.setAddress(email);
                emails.add(ea);
            }
            graphContact.setEmailAddresses(emails);
        }

        if (contact.businessPhones() != null) graphContact.setBusinessPhones(contact.businessPhones());
        if (contact.homePhones() != null) graphContact.setHomePhones(contact.homePhones());
        if (contact.mobilePhone() != null) graphContact.setMobilePhone(contact.mobilePhone());
        if (contact.imAddresses() != null) graphContact.setImAddresses(contact.imAddresses());

        if (contact.businessAddress() != null) graphContact.setBusinessAddress(mapAddress(contact.businessAddress()));
        if (contact.homeAddress() != null) graphContact.setHomeAddress(mapAddress(contact.homeAddress()));
        if (contact.otherAddress() != null) graphContact.setOtherAddress(mapAddress(contact.otherAddress()));

        if (contact.birthday() != null) {
            graphContact.setBirthday(java.time.OffsetDateTime.of(contact.birthday(), java.time.LocalTime.MIDNIGHT, java.time.ZoneOffset.UTC));
        }
        
        if (contact.spouseName() != null) graphContact.setSpouseName(contact.spouseName());
        if (contact.children() != null) graphContact.setChildren(contact.children());
        if (contact.personalNotes() != null) graphContact.setPersonalNotes(contact.personalNotes());
        if (contact.categories() != null) graphContact.setCategories(contact.categories());

        return graphContact;
    }

    private com.microsoft.graph.models.PhysicalAddress mapAddress(org.kartofelkorb.model.PhysicalAddress address) {
        if (address == null) return null;
        com.microsoft.graph.models.PhysicalAddress pa = new com.microsoft.graph.models.PhysicalAddress();
        if (address.street() != null) pa.setStreet(address.street());
        if (address.city() != null) pa.setCity(address.city());
        if (address.state() != null) pa.setState(address.state());
        if (address.countryOrRegion() != null) pa.setCountryOrRegion(address.countryOrRegion());
        if (address.postalCode() != null) pa.setPostalCode(address.postalCode());
        return pa;
    }
}
