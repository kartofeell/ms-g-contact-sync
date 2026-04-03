package org.kartofelkorb.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.kartofelkorb.model.Contact;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CsvContactReaderTest {

    @TempDir
    Path tempDir;

    @Test
    void testReadContacts() throws IOException {
        Path filePath = tempDir.resolve("test_contacts.csv");
        String csvContent = "ID,DisplayName,GivenName,Surname,MiddleName,NickName,Title,Generation,Initials,FileAs,YomiGivenName,YomiSurname,YomiCompanyName,JobTitle,CompanyName,Department,OfficeLocation,Manager,AssistantName,Profession,BusinessHomePage,EmailAddresses,BusinessPhones,HomePhones,MobilePhone,IMAddresses,BusinessStreet,BusinessCity,BusinessState,BusinessCountry,BusinessPostalCode,HomeStreet,HomeCity,HomeState,HomeCountry,HomePostalCode,OtherStreet,OtherCity,OtherState,OtherCountry,OtherPostalCode,Birthday,SpouseName,Children,PersonalNotes,Categories,CreatedDateTime,LastModifiedDateTime,Source\n" +
                "1,John Doe,John,Doe,,Johnny,,,,,YomiG,,,,,,,,,,,john@example.com,123,,789,,Street 1,City 1,,,,,,,,,,,,,,2023-01-01,,Child,,Cat,2023-01-01T10:00:00Z,,Hotmail\n";
        
        Files.writeString(filePath, csvContent);

        CsvContactReader reader = new CsvContactReader(filePath);
        List<Contact> contacts = reader.readAll();

        assertEquals(1, contacts.size());
        Contact c = contacts.get(0);
        
        assertEquals("1", c.id());
        assertEquals("John Doe", c.displayName());
        assertEquals("john@example.com", c.emailAddresses().get(0));
        assertEquals("Street 1", c.businessAddress().street());
        assertEquals("City 1", c.businessAddress().city());
        assertEquals("Child", c.children().get(0));
        assertEquals("Cat", c.categories().get(0));
        assertEquals("Hotmail", c.source());
    }
}
