package org.kartofelkorb.cli;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.ReplicationService;
import picocli.CommandLine.Command;

import java.util.List;

@Command(name = "replicate", description = "Replicate contacts across sources")
public class ReplicateCmd extends BaseCommand {

    @Override
    public Integer call() throws Exception {
        System.out.println("Starting Replication...");

        List<Contact> contacts = loadRequiredContacts(getConfig().contactenatedCsvPath(), "Concatenated contacts", "concatenate");
        if (contacts == null) return 1;

        List<ContactResolution> resolutions = loadResolutions(getConfig().cleanupCsvPath(), "Cleaned up contacts");
        if (resolutions.isEmpty()) {
            System.out.println("No cleanup contacts file found. Proceeding without cleanup operations.");
        }

        System.out.println("Performing replication matching...");
        ReplicationService replicationService = getFactory().createReplicationService();
        List<ContactResolution> operations = replicationService.replicate(contacts, resolutions, System.in, System.out);

        storeResolutions(operations, getConfig().replicationCsvPath(), "replication operations");
        System.out.println("Replication Done!");

        return 0;
    }
}
