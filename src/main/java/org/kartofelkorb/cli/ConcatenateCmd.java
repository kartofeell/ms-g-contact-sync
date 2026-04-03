package org.kartofelkorb.cli;

import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.ServiceFactory;
import org.kartofelkorb.service.impl.CsvContactReader;
import org.kartofelkorb.service.impl.CsvContactStorage;
import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "concatenate", description = "Concatenate previously fetched contacts from both sources")
public class ConcatenateCmd implements Callable<Integer> {

    @ParentCommand
    private Main main;

    @Override
    public Integer call() throws Exception {
        ServiceFactory factory = main.getServiceFactory();
        AppConfig config = factory.getConfig();

        System.out.println("Starting Contact Concatenate...");
        List<Contact> allContacts = new ArrayList<>();

        Path hotmailPath = Paths.get(config.hotmailCsvPath());
        if (Files.exists(hotmailPath)) {
            System.out.println("Reading Hotmail contacts...");
            CsvContactReader reader = factory.createContactReader(config.hotmailCsvPath());
            List<Contact> hotmailContacts = reader.readAll();
            for (Contact c : hotmailContacts) {
                allContacts.add(c.withSource("Hotmail"));
            }
        } else {
            System.out.println("Hotmail contacts file not found: " + config.hotmailCsvPath());
        }

        Path gmailPath = Paths.get(config.gmailCsvPath());
        if (Files.exists(gmailPath)) {
            System.out.println("Reading Gmail contacts...");
            CsvContactReader reader = factory.createContactReader(config.gmailCsvPath());
            List<Contact> gmailContacts = reader.readAll();
            for (Contact c : gmailContacts) {
                allContacts.add(c.withSource("Gmail"));
            }
        } else {
            System.out.println("Gmail contacts file not found: " + config.gmailCsvPath());
        }

        Path contactenatedPath = Paths.get(config.contactenatedCsvPath());
        System.out.println("Storing " + allContacts.size() + " concatenated contacts to " + contactenatedPath.toAbsolutePath() + "...");
        CsvContactStorage storage = factory.createContactStorage(config.contactenatedCsvPath());
        storage.store(allContacts);
        System.out.println("Concatenate Done!");

        return 0;
    }
}
