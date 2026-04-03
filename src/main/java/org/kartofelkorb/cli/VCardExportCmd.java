package org.kartofelkorb.cli;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.impl.VCardContactStorage;
import picocli.CommandLine.Command;

import java.nio.file.Paths;
import java.util.List;

@Command(name = "export-vcard", description = "Convert concatenated CSV to VCard format")
public class VCardExportCmd extends BaseCommand {

    @Override
    public Integer call() throws Exception {
        System.out.println("Starting VCard Export...");

        List<Contact> contacts = loadRequiredContacts(getConfig().contactenatedCsvPath(), "Concatenated contacts", "concatenate");
        if (contacts == null) return 1;

        System.out.println("Exporting " + contacts.size() + " contacts to VCard format at " + Paths.get(getConfig().vcardPath()).toAbsolutePath() + "...");
        VCardContactStorage storage = getFactory().createVCardStorage(getConfig().vcardPath());
        storage.store(contacts);
        System.out.println("VCard Export Done!");

        return 0;
    }
}
