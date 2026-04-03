package org.kartofelkorb.cli;

import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.impl.HotmailContactFetcher;
import picocli.CommandLine.Command;

import java.util.List;

@Command(name = "microsoft", description = "Fetch contacts from Hotmail/Outlook using Microsoft Graph")
public class FetchMicrosoftCmd extends BaseCommand {

    @Override
    public Integer call() throws Exception {
        System.out.println("Starting Hotmail Contact Fetch...");
        
        GraphServiceClient graphClient = getFactory().createMicrosoftGraphClient();
        HotmailContactFetcher fetcher = getFactory().createMicrosoftFetcher(graphClient);

        System.out.println("Fetching contacts from Hotmail...");
        List<Contact> contacts = fetcher.fetchAll();
        System.out.println("Fetched " + contacts.size() + " Hotmail contacts.");

        storeContacts(contacts, getConfig().hotmailCsvPath(), "Hotmail contacts");
        System.out.println("Hotmail Fetch Done!");
        
        return 0;
    }
}
