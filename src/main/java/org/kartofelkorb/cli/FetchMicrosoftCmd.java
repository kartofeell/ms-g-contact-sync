package org.kartofelkorb.cli;

import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.ServiceFactory;
import org.kartofelkorb.service.impl.CsvContactStorage;
import org.kartofelkorb.service.impl.HotmailContactFetcher;
import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;

import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "microsoft", description = "Fetch contacts from Hotmail/Outlook using Microsoft Graph")
public class FetchMicrosoftCmd implements Callable<Integer> {

    @ParentCommand
    private Main main;

    @Override
    public Integer call() throws Exception {
        ServiceFactory factory = main.getServiceFactory();
        AppConfig config = factory.getConfig();
        
        System.out.println("Starting Hotmail Contact Fetch...");
        
        GraphServiceClient graphClient = factory.createMicrosoftGraphClient();
        HotmailContactFetcher fetcher = factory.createMicrosoftFetcher(graphClient);
        CsvContactStorage storage = factory.createContactStorage(config.hotmailCsvPath());

        System.out.println("Fetching contacts from Hotmail...");
        List<Contact> contacts = fetcher.fetchAll();
        System.out.println("Fetched " + contacts.size() + " Hotmail contacts.");

        System.out.println("Storing contacts to " + config.hotmailCsvPath() + "...");
        storage.store(contacts);
        System.out.println("Hotmail Fetch Done!");
        
        return 0;
    }
}
