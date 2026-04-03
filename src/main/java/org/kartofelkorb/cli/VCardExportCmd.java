package org.kartofelkorb.cli;

import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.ServiceFactory;
import org.kartofelkorb.service.impl.CsvContactReader;
import org.kartofelkorb.service.impl.VCardContactStorage;
import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "export-vcard", description = "Convert concatenated CSV to VCard format")
public class VCardExportCmd implements Callable<Integer> {

    @ParentCommand
    private Main main;

    @Override
    public Integer call() throws Exception {
        ServiceFactory factory = main.getServiceFactory();
        AppConfig config = factory.getConfig();

        System.out.println("Starting VCard Export...");
        Path concatenatedPath = Paths.get(config.contactenatedCsvPath());
        if (!Files.exists(concatenatedPath)) {
            System.out.println("Concatenated contacts file not found: " + config.contactenatedCsvPath());
            System.out.println("Please run 'concatenate' first.");
            return 1;
        }

        System.out.println("Reading concatenated contacts...");
        CsvContactReader reader = factory.createContactReader(config.contactenatedCsvPath());
        List<Contact> contacts = reader.readAll();

        Path vcardPath = Paths.get(config.vcardPath());
        System.out.println("Exporting " + contacts.size() + " contacts to VCard format at " + vcardPath.toAbsolutePath() + "...");
        VCardContactStorage storage = factory.createVCardStorage(config.vcardPath());
        storage.store(contacts);
        System.out.println("VCard Export Done!");

        return 0;
    }
}
