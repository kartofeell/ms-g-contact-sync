package org.kartofelkorb.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record Contact(
    String id,
    // Name properties
    String displayName,
    String givenName,
    String surname,
    String middleName,
    String nickName,
    String title,
    String generation,
    String initials,
    String fileAs,
    String yomiGivenName,
    String yomiSurname,
    String yomiCompanyName,

    // Work properties
    String jobTitle,
    String companyName,
    String department,
    String officeLocation,
    String manager,
    String assistantName,
    String profession,
    String businessHomePage,

    // Contact Information
    List<String> emailAddresses,
    List<String> businessPhones,
    List<String> homePhones,
    String mobilePhone,
    List<String> imAddresses,

    // Address properties
    PhysicalAddress businessAddress,
    PhysicalAddress homeAddress,
    PhysicalAddress otherAddress,

    // Personal details
    LocalDate birthday,
    String spouseName,
    List<String> children,
    String personalNotes,

    // Metadata
    List<String> categories,
    OffsetDateTime createdDateTime,
    OffsetDateTime lastModifiedDateTime,
    
    // Source
    String source
) {
    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return builder().from(this);
    }

    public Contact withSource(String newSource) {
        return toBuilder().source(newSource).build();
    }

    public Contact withDisplayName(String newDisplayName) {
        return toBuilder().displayName(newDisplayName).build();
    }

    public List<String> allPhones() {
        List<String> all = new ArrayList<>();
        if (businessPhones != null) all.addAll(businessPhones);
        if (homePhones != null) all.addAll(homePhones);
        if (mobilePhone != null) all.add(mobilePhone);
        return all;
    }

    public String normalizedName() {
        String name = displayName;
        if (name == null || name.isBlank()) {
            String first = givenName == null ? "" : givenName;
            String last = surname == null ? "" : surname;
            name = first + last;
        }
        return name.replaceAll("\\s+", "").toLowerCase();
    }

    public static class Builder {
        private String id;
        private String displayName;
        private String givenName;
        private String surname;
        private String middleName;
        private String nickName;
        private String title;
        private String generation;
        private String initials;
        private String fileAs;
        private String yomiGivenName;
        private String yomiSurname;
        private String yomiCompanyName;
        private String jobTitle;
        private String companyName;
        private String department;
        private String officeLocation;
        private String manager;
        private String assistantName;
        private String profession;
        private String businessHomePage;
        private List<String> emailAddresses = new ArrayList<>();
        private List<String> businessPhones = new ArrayList<>();
        private List<String> homePhones = new ArrayList<>();
        private String mobilePhone;
        private List<String> imAddresses = new ArrayList<>();
        private PhysicalAddress businessAddress;
        private PhysicalAddress homeAddress;
        private PhysicalAddress otherAddress;
        private LocalDate birthday;
        private String spouseName;
        private List<String> children = new ArrayList<>();
        private String personalNotes;
        private List<String> categories = new ArrayList<>();
        private OffsetDateTime createdDateTime;
        private OffsetDateTime lastModifiedDateTime;
        private String source;

        public Builder id(String id) { this.id = id; return this; }
        public Builder displayName(String displayName) { this.displayName = displayName; return this; }
        public Builder givenName(String givenName) { this.givenName = givenName; return this; }
        public Builder surname(String surname) { this.surname = surname; return this; }
        public Builder middleName(String middleName) { this.middleName = middleName; return this; }
        public Builder nickName(String nickName) { this.nickName = nickName; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder generation(String generation) { this.generation = generation; return this; }
        public Builder initials(String initials) { this.initials = initials; return this; }
        public Builder fileAs(String fileAs) { this.fileAs = fileAs; return this; }
        public Builder yomiGivenName(String yomiGivenName) { this.yomiGivenName = yomiGivenName; return this; }
        public Builder yomiSurname(String yomiSurname) { this.yomiSurname = yomiSurname; return this; }
        public Builder yomiCompanyName(String yomiCompanyName) { this.yomiCompanyName = yomiCompanyName; return this; }
        public Builder jobTitle(String jobTitle) { this.jobTitle = jobTitle; return this; }
        public Builder companyName(String companyName) { this.companyName = companyName; return this; }
        public Builder department(String department) { this.department = department; return this; }
        public Builder officeLocation(String officeLocation) { this.officeLocation = officeLocation; return this; }
        public Builder manager(String manager) { this.manager = manager; return this; }
        public Builder assistantName(String assistantName) { this.assistantName = assistantName; return this; }
        public Builder profession(String profession) { this.profession = profession; return this; }
        public Builder businessHomePage(String businessHomePage) { this.businessHomePage = businessHomePage; return this; }
        public Builder emailAddresses(List<String> emailAddresses) { this.emailAddresses = emailAddresses != null ? new ArrayList<>(emailAddresses) : new ArrayList<>(); return this; }
        public Builder businessPhones(List<String> businessPhones) { this.businessPhones = businessPhones != null ? new ArrayList<>(businessPhones) : new ArrayList<>(); return this; }
        public Builder homePhones(List<String> homePhones) { this.homePhones = homePhones != null ? new ArrayList<>(homePhones) : new ArrayList<>(); return this; }
        public Builder mobilePhone(String mobilePhone) { this.mobilePhone = mobilePhone; return this; }
        public Builder imAddresses(List<String> imAddresses) { this.imAddresses = imAddresses != null ? new ArrayList<>(imAddresses) : new ArrayList<>(); return this; }
        public Builder businessAddress(PhysicalAddress businessAddress) { this.businessAddress = businessAddress; return this; }
        public Builder homeAddress(PhysicalAddress homeAddress) { this.homeAddress = homeAddress; return this; }
        public Builder otherAddress(PhysicalAddress otherAddress) { this.otherAddress = otherAddress; return this; }
        public Builder birthday(LocalDate birthday) { this.birthday = birthday; return this; }
        public Builder spouseName(String spouseName) { this.spouseName = spouseName; return this; }
        public Builder children(List<String> children) { this.children = children != null ? new ArrayList<>(children) : new ArrayList<>(); return this; }
        public Builder personalNotes(String personalNotes) { this.personalNotes = personalNotes; return this; }
        public Builder categories(List<String> categories) { this.categories = categories != null ? new ArrayList<>(categories) : new ArrayList<>(); return this; }
        public Builder createdDateTime(OffsetDateTime createdDateTime) { this.createdDateTime = createdDateTime; return this; }
        public Builder lastModifiedDateTime(OffsetDateTime lastModifiedDateTime) { this.lastModifiedDateTime = lastModifiedDateTime; return this; }
        public Builder source(String source) { this.source = source; return this; }

        public Builder from(Contact contact) {
            if (contact == null) return this;
            return this.id(contact.id())
                .displayName(contact.displayName())
                .givenName(contact.givenName())
                .surname(contact.surname())
                .middleName(contact.middleName())
                .nickName(contact.nickName())
                .title(contact.title())
                .generation(contact.generation())
                .initials(contact.initials())
                .fileAs(contact.fileAs())
                .yomiGivenName(contact.yomiGivenName())
                .yomiSurname(contact.yomiSurname())
                .yomiCompanyName(contact.yomiCompanyName())
                .jobTitle(contact.jobTitle())
                .companyName(contact.companyName())
                .department(contact.department())
                .officeLocation(contact.officeLocation())
                .manager(contact.manager())
                .assistantName(contact.assistantName())
                .profession(contact.profession())
                .businessHomePage(contact.businessHomePage())
                .emailAddresses(contact.emailAddresses())
                .businessPhones(contact.businessPhones())
                .homePhones(contact.homePhones())
                .mobilePhone(contact.mobilePhone())
                .imAddresses(contact.imAddresses())
                .businessAddress(contact.businessAddress())
                .homeAddress(contact.homeAddress())
                .otherAddress(contact.otherAddress())
                .birthday(contact.birthday())
                .spouseName(contact.spouseName())
                .children(contact.children())
                .personalNotes(contact.personalNotes())
                .categories(contact.categories())
                .createdDateTime(contact.createdDateTime())
                .lastModifiedDateTime(contact.lastModifiedDateTime())
                .source(contact.source());
        }

        public Contact build() {
            return new Contact(
                id, displayName, givenName, surname, middleName, nickName, title, generation, initials, fileAs,
                yomiGivenName, yomiSurname, yomiCompanyName,
                jobTitle, companyName, department, officeLocation, manager, assistantName, profession, businessHomePage,
                emailAddresses, businessPhones, homePhones, mobilePhone, imAddresses,
                businessAddress, homeAddress, otherAddress,
                birthday, spouseName, children, personalNotes,
                categories, createdDateTime, lastModifiedDateTime,
                source
            );
        }
    }
}
