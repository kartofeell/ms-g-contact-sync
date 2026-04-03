package org.kartofelkorb.cli;

import com.google.api.services.people.v1.PeopleService;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.impl.GmailContactFetcher;
import picocli.CommandLine.Command;

import java.util.List;

@Command(name = "google", description = "Fetch contacts from Gmail using People API")
public class FetchGoogleCmd extends BaseCommand {

    @Override
    public Integer call() throws Exception {
        System.out.println("Starting Gmail Contact Fetch...");

        PeopleService peopleService = getFactory().createGooglePeopleService();
        GmailContactFetcher fetcher = getFactory().createGoogleFetcher(peopleService);

        System.out.println("Fetching contacts from Gmail...");
        List<Contact> contacts = fetcher.fetchAll();
        System.out.println("Fetched " + contacts.size() + " Gmail contacts.");

        storeContacts(contacts, getConfig().gmailCsvPath(), "Gmail contacts");
        System.out.println("Gmail Fetch Done!");

        return 0;
    }
}
