package org.kartofelkorb.cli;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.service.DuplicateFinder;
import picocli.CommandLine.Command;

import java.util.List;

@Command(name = "find-duplicates", description = "Find duplicates in the concatenated contacts CSV")
public class FindDuplicatesCmd extends BaseCommand {

    @Override
    public Integer call() throws Exception {
        System.out.println("Starting Find Duplicates...");

        List<Contact> contacts = loadRequiredContacts(getConfig().contactenatedCsvPath(), "Concatenated contacts", "concatenate");
        if (contacts == null) return 1;

        System.out.println("Finding duplicates...");
        DuplicateFinder finder = getFactory().createDuplicateFinder();
        List<DuplicateMatch> matches = finder.findDuplicates(contacts);

        System.out.println("Exporting " + matches.size() + " duplicate matches to " + getConfig().duplicatesCsvPath() + "...");
        getFactory().storeDuplicateMatches(matches, getConfig().duplicatesCsvPath());
        System.out.println("Find Duplicates Done!");

        return 0;
    }
}
