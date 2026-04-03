package org.kartofelkorb.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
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
    OffsetDateTime lastModifiedDateTime
) {}
