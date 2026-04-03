package org.kartofelkorb.cli;

import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.impl.HotmailContactFetcher;
import org.kartofelkorb.service.MicrosoftSyncService;
import picocli.CommandLine.Command;

import java.util.List;

@Command(name = "microsoft", description = "Synchronize replication operations with Hotmail server")
public class SyncMicrosoftCmd extends BaseCommand {

    @Override
    public Integer call() throws Exception {
        System.out.println("Starting Hotmail Synchronization...");

        GraphServiceClient graphClient = getFactory().createMicrosoftGraphClient("Contacts.ReadWrite");
        HotmailContactFetcher fetcher = getFactory().createMicrosoftFetcher(graphClient);
        
        System.out.println("Fetching backup of Hotmail contacts...");
        List<Contact> backupContacts = fetcher.fetchAll();

        List<ContactResolution> operations = loadRequiredResolutions(getConfig().replicationCsvPath(), "Replication", "replicate");
        if (operations == null) return 1;

        MicrosoftSyncService syncService = getFactory().createMicrosoftSyncService(graphClient);
        List<ContactResolution> resolvedConflicts = syncService.sync(operations, backupContacts, System.in, System.out);

        storeResolutions(resolvedConflicts, getConfig().hotmailSyncResolutionsCsvPath(), "resolved conflicts");
        
        return 0;
    }
}
