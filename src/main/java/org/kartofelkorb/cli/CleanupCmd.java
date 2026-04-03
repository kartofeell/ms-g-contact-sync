package org.kartofelkorb.cli;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.CleanupService;
import picocli.CommandLine.Command;

import java.util.List;

@Command(name = "cleanup", description = "Clean up whitespaces from contacts and merge with resolutions")
public class CleanupCmd extends BaseCommand {

    @Override
    public Integer call() throws Exception {
        System.out.println("Starting Cleanup...");

        List<Contact> contacts = loadRequiredContacts(getConfig().contactenatedCsvPath(), "Concatenated contacts", "concatenate");
        if (contacts == null) return 1;

        List<ContactResolution> resolutions = loadResolutions(getConfig().mergedResolutionsCsvPath(), "Merged resolutions");
        if (resolutions.isEmpty()) {
            System.out.println("No merged resolutions file found. Proceeding with contacts only.");
        }

        System.out.println("Performing cleanup...");
        CleanupService cleanupService = getFactory().createCleanupService();
        List<ContactResolution> cleanupOutput = cleanupService.performCleanup(contacts, resolutions);

        storeResolutions(cleanupOutput, getConfig().cleanupCsvPath(), "cleanup operations");

        System.out.println("Cleanup Done!");

        return 0;
    }
}
