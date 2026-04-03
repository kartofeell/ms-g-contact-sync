package org.kartofelkorb.cli;

import com.google.api.services.people.v1.PeopleService;
import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.impl.GmailContactFetcher;
import org.kartofelkorb.service.GoogleSyncService;
import org.kartofelkorb.service.ResolutionReader;
import org.kartofelkorb.service.ResolutionStorage;
import org.kartofelkorb.service.ServiceFactory;
import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "google", description = "Synchronize replication operations with GMail server")
public class SyncGoogleCmd implements Callable<Integer> {

    @ParentCommand
    private Main main;

    @Override
    public Integer call() throws Exception {
        ServiceFactory factory = main.getServiceFactory();
        AppConfig config = factory.getConfig();

        System.out.println("Starting Gmail Synchronization...");

        PeopleService peopleService = factory.createGooglePeopleService();
        GmailContactFetcher fetcher = factory.createGoogleFetcher(peopleService);
        
        System.out.println("Fetching backup of Gmail contacts...");
        List<Contact> backupContacts = fetcher.fetchAll();

        Path replicationPath = Paths.get(config.replicationCsvPath());
        if (!Files.exists(replicationPath)) {
            System.out.println("Replication file not found: " + config.replicationCsvPath());
            return 1;
        }

        ResolutionReader reader = factory.createResolutionReader(config.replicationCsvPath());
        List<ContactResolution> operations = reader.readAll();

        GoogleSyncService syncService = factory.createGoogleSyncService(peopleService);
        List<ContactResolution> resolvedConflicts = syncService.sync(operations, backupContacts, System.in, System.out);

        Path resolutionsPath = Paths.get(config.gmailSyncResolutionsCsvPath());
        System.out.println("Saving resolved conflicts to " + resolutionsPath.toAbsolutePath() + "...");
        ResolutionStorage storage = factory.createResolutionStorage(config.gmailSyncResolutionsCsvPath());
        storage.store(resolvedConflicts);

        return 0;
    }
}
