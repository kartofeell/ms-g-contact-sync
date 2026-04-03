package org.kartofelkorb.cli;

import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.service.DuplicateFinder;
import org.kartofelkorb.service.DuplicateMatchStorage;
import org.kartofelkorb.service.ServiceFactory;
import org.kartofelkorb.service.impl.CsvContactReader;
import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "find-duplicates", description = "Find duplicates in the concatenated contacts CSV")
public class FindDuplicatesCmd implements Callable<Integer> {

    @ParentCommand
    private Main main;

    @Override
    public Integer call() throws Exception {
        ServiceFactory factory = main.getServiceFactory();
        AppConfig config = factory.getConfig();

        System.out.println("Starting Find Duplicates...");
        Path concatenatedPath = Paths.get(config.contactenatedCsvPath());
        if (!Files.exists(concatenatedPath)) {
            System.out.println("Concatenated contacts file not found: " + config.contactenatedCsvPath());
            System.out.println("Please run 'concatenate' first.");
            return 1;
        }

        System.out.println("Reading concatenated contacts...");
        CsvContactReader reader = factory.createContactReader(config.contactenatedCsvPath());
        List<Contact> contacts = reader.readAll();

        System.out.println("Finding duplicates...");
        DuplicateFinder finder = factory.createDuplicateFinder();
        List<DuplicateMatch> matches = finder.findDuplicates(contacts);

        Path duplicatesPath = Paths.get(config.duplicatesCsvPath());
        System.out.println("Exporting " + matches.size() + " duplicate matches to " + duplicatesPath.toAbsolutePath() + "...");
        DuplicateMatchStorage storage = factory.createDuplicateMatchStorage(config.duplicatesCsvPath());
        storage.store(matches);
        System.out.println("Find Duplicates Done!");

        return 0;
    }
}
