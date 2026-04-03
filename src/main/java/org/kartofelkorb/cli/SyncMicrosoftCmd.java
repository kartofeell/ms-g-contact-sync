package org.kartofelkorb.cli;

import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.impl.HotmailContactFetcher;
import org.kartofelkorb.service.MicrosoftSyncService;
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

@Command(name = "microsoft", description = "Synchronize replication operations with Hotmail server")
public class SyncMicrosoftCmd implements Callable<Integer> {

    @ParentCommand
    private Main main;

    @Override
    public Integer call() throws Exception {
        ServiceFactory factory = main.getServiceFactory();
        AppConfig config = factory.getConfig();

        System.out.println("Starting Hotmail Synchronization...");

        GraphServiceClient graphClient = factory.createMicrosoftGraphClient("Contacts.ReadWrite");
        HotmailContactFetcher fetcher = factory.createMicrosoftFetcher(graphClient);
        
        System.out.println("Fetching backup of Hotmail contacts...");
        List<Contact> backupContacts = fetcher.fetchAll();

        Path replicationPath = Paths.get(config.replicationCsvPath());
        if (!Files.exists(replicationPath)) {
            System.out.println("Replication file not found: " + config.replicationCsvPath());
            return 1;
        }

        ResolutionReader reader = factory.createResolutionReader(config.replicationCsvPath());
        List<ContactResolution> operations = reader.readAll();

        MicrosoftSyncService syncService = factory.createMicrosoftSyncService(graphClient);
        List<ContactResolution> resolvedConflicts = syncService.sync(operations, backupContacts, System.in, System.out);

        Path resolutionsPath = Paths.get(config.hotmailSyncResolutionsCsvPath());
        System.out.println("Saving resolved conflicts to " + resolutionsPath.toAbsolutePath() + "...");
        ResolutionStorage storage = factory.createResolutionStorage(config.hotmailSyncResolutionsCsvPath());
        storage.store(resolvedConflicts);
        
        return 0;
    }
}
