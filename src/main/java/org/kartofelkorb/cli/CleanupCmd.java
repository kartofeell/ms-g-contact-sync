package org.kartofelkorb.cli;

import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.CleanupService;
import org.kartofelkorb.service.ResolutionReader;
import org.kartofelkorb.service.ResolutionStorage;
import org.kartofelkorb.service.ServiceFactory;
import org.kartofelkorb.service.impl.CsvContactReader;
import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "cleanup", description = "Clean up whitespaces from contacts and merge with resolutions")
public class CleanupCmd implements Callable<Integer> {

    @ParentCommand
    private Main main;

    @Override
    public Integer call() throws Exception {
        ServiceFactory factory = main.getServiceFactory();
        AppConfig config = factory.getConfig();

        System.out.println("Starting Cleanup...");
        Path concatenatedPath = Paths.get(config.contactenatedCsvPath());
        if (!Files.exists(concatenatedPath)) {
            System.out.println("Concatenated contacts file not found: " + config.contactenatedCsvPath());
            System.out.println("Please run 'concatenate' first.");
            return 1;
        }

        System.out.println("Reading concatenated contacts...");
        CsvContactReader contactReader = factory.createContactReader(config.contactenatedCsvPath());
        List<Contact> contacts = contactReader.readAll();

        List<ContactResolution> resolutions = new ArrayList<>();
        Path resolutionsPath = Paths.get(config.mergedResolutionsCsvPath());
        if (Files.exists(resolutionsPath)) {
            System.out.println("Reading merged resolutions...");
            ResolutionReader resolutionReader = factory.createResolutionReader(config.mergedResolutionsCsvPath());
            resolutions = resolutionReader.readAll();
        } else {
            System.out.println("No merged resolutions file found. Proceeding with contacts only.");
        }

        System.out.println("Performing cleanup...");
        CleanupService cleanupService = factory.createCleanupService();
        List<ContactResolution> cleanupOutput = cleanupService.performCleanup(contacts, resolutions);

        Path cleanupPath = Paths.get(config.cleanupCsvPath());
        System.out.println("Exporting " + cleanupOutput.size() + " cleanup operations to " + cleanupPath.toAbsolutePath() + "...");
        ResolutionStorage storage = factory.createResolutionStorage(config.cleanupCsvPath());
        storage.store(cleanupOutput);

        System.out.println("Cleanup Done!");

        return 0;
    }
}
