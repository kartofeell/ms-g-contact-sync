package org.kartofelkorb.cli;

import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.ReplicationService;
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

@Command(name = "replicate", description = "Replicate contacts across sources")
public class ReplicateCmd implements Callable<Integer> {

    @ParentCommand
    private Main main;

    @Override
    public Integer call() throws Exception {
        ServiceFactory factory = main.getServiceFactory();
        AppConfig config = factory.getConfig();

        System.out.println("Starting Replication...");
        Path concatenatedPath = Paths.get(config.contactenatedCsvPath());
        if (!Files.exists(concatenatedPath)) {
            System.out.println("Concatenated contacts file not found: " + config.contactenatedCsvPath());
            System.out.println("Please run 'concatenate' first.");
            return 1;
        }

        System.out.println("Reading concatenated contacts...");
        CsvContactReader contactReader = factory.createContactReader(config.contactenatedCsvPath());
        List<Contact> contacts = contactReader.readAll();

        Path cleanupPath = Paths.get(config.cleanupCsvPath());
        List<ContactResolution> resolutions = new ArrayList<>();
        if (Files.exists(cleanupPath)) {
            System.out.println("Reading cleaned up contacts...");
            ResolutionReader resolutionReader = factory.createResolutionReader(config.cleanupCsvPath());
            resolutions = resolutionReader.readAll();
        } else {
            System.out.println("No cleanup contacts file found. Proceeding without cleanup operations.");
        }

        System.out.println("Performing replication matching...");
        ReplicationService replicationService = factory.createReplicationService();
        List<ContactResolution> operations = replicationService.replicate(contacts, resolutions, System.in, System.out);

        Path replicationPath = Paths.get(config.replicationCsvPath());
        System.out.println("Exporting " + operations.size() + " replication operations to " + replicationPath.toAbsolutePath() + "...");
        ResolutionStorage storage = factory.createResolutionStorage(config.replicationCsvPath());
        storage.store(operations);

        System.out.println("Replication Done!");

        return 0;
    }
}
