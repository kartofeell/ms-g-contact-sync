package org.kartofelkorb.cli;

import org.kartofelkorb.model.Contact;
import picocli.CommandLine.Command;

import java.util.ArrayList;
import java.util.List;

@Command(name = "concatenate", description = "Concatenate previously fetched contacts from both sources")
public class ConcatenateCmd extends BaseCommand {

    @Override
    public Integer call() throws Exception {
        System.out.println("Starting Contact Concatenate...");
        List<Contact> allContacts = new ArrayList<>();

        List<Contact> hotmailContacts = loadContacts(getConfig().hotmailCsvPath(), "Hotmail contacts");
        for (Contact c : hotmailContacts) {
            allContacts.add(c.withSource("Hotmail"));
        }

        List<Contact> gmailContacts = loadContacts(getConfig().gmailCsvPath(), "Gmail contacts");
        for (Contact c : gmailContacts) {
            allContacts.add(c.withSource("Gmail"));
        }

        storeContacts(allContacts, getConfig().contactenatedCsvPath(), "concatenated contacts");
        System.out.println("Concatenate Done!");

        return 0;
    }
}
