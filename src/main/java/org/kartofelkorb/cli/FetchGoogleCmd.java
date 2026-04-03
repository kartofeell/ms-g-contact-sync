package org.kartofelkorb.cli;

import com.google.api.services.people.v1.PeopleService;
import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.ServiceFactory;
import org.kartofelkorb.service.impl.CsvContactStorage;
import org.kartofelkorb.service.impl.GmailContactFetcher;
import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;

import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "google", description = "Fetch contacts from Gmail using People API")
public class FetchGoogleCmd implements Callable<Integer> {

    @ParentCommand
    private Main main;

    @Override
    public Integer call() throws Exception {
        ServiceFactory factory = main.getServiceFactory();
        AppConfig config = factory.getConfig();

        System.out.println("Starting Gmail Contact Fetch...");

        PeopleService peopleService = factory.createGooglePeopleService();
        GmailContactFetcher fetcher = factory.createGoogleFetcher(peopleService);
        CsvContactStorage storage = factory.createContactStorage(config.gmailCsvPath());

        System.out.println("Fetching contacts from Gmail...");
        List<Contact> contacts = fetcher.fetchAll();
        System.out.println("Fetched " + contacts.size() + " Gmail contacts.");

        System.out.println("Storing contacts to " + config.gmailCsvPath() + "...");
        storage.store(contacts);
        System.out.println("Gmail Fetch Done!");

        return 0;
    }
}
