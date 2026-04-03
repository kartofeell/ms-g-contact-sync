package org.kartofelkorb.cli;

import com.google.api.services.people.v1.PeopleService;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.impl.GmailContactFetcher;
import org.kartofelkorb.service.GoogleSyncService;
import picocli.CommandLine.Command;

import java.util.List;

@Command(name = "google", description = "Synchronize replication operations with GMail server")
public class SyncGoogleCmd extends BaseCommand {

    @Override
    public Integer call() throws Exception {
        System.out.println("Starting Gmail Synchronization...");

        PeopleService peopleService = getFactory().createGooglePeopleService();
        GmailContactFetcher fetcher = getFactory().createGoogleFetcher(peopleService);
        
        System.out.println("Fetching backup of Gmail contacts...");
        List<Contact> backupContacts = fetcher.fetchAll();

        List<ContactResolution> operations = loadRequiredResolutions(getConfig().replicationCsvPath(), "Replication", "replicate");
        if (operations == null) return 1;

        GoogleSyncService syncService = getFactory().createGoogleSyncService(peopleService);
        List<ContactResolution> resolvedConflicts = syncService.sync(operations, backupContacts, System.in, System.out);

        storeResolutions(resolvedConflicts, getConfig().gmailSyncResolutionsCsvPath(), "resolved conflicts");

        return 0;
    }
}
