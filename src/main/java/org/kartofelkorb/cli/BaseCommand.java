package org.kartofelkorb.cli;

import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.service.ServiceFactory;
import picocli.CommandLine.ParentCommand;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

public abstract class BaseCommand implements Callable<Integer> {

    @ParentCommand
    protected Main main;

    protected ServiceFactory getFactory() {
        return main.getServiceFactory();
    }

    protected AppConfig getConfig() {
        return getFactory().getConfig();
    }

    protected List<Contact> loadContacts(String path, String name) throws IOException {
        if (!Files.exists(Paths.get(path))) {
            System.out.println(name + " file not found: " + path);
            return Collections.emptyList();
        }
        System.out.println("Reading " + name.toLowerCase() + "...");
        return getFactory().loadContacts(path);
    }

    protected List<Contact> loadRequiredContacts(String path, String name, String prerequisite) throws IOException {
        if (!Files.exists(Paths.get(path))) {
            System.out.println(name + " file not found: " + path);
            if (prerequisite != null) {
                System.out.println("Please run '" + prerequisite + "' first.");
            }
            return null;
        }
        System.out.println("Reading " + name.toLowerCase() + "...");
        return getFactory().loadContacts(path);
    }

    protected List<ContactResolution> loadResolutions(String path, String name) throws IOException {
        if (!Files.exists(Paths.get(path))) {
            System.out.println(name + " file not found: " + path);
            return Collections.emptyList();
        }
        System.out.println("Reading " + name.toLowerCase() + "...");
        return getFactory().loadResolutions(path);
    }

    protected List<ContactResolution> loadRequiredResolutions(String path, String name, String prerequisite) throws IOException {
        if (!Files.exists(Paths.get(path))) {
            System.out.println(name + " file not found: " + path);
            if (prerequisite != null) {
                System.out.println("Please run '" + prerequisite + "' first.");
            }
            return null;
        }
        System.out.println("Reading " + name.toLowerCase() + "...");
        return getFactory().loadResolutions(path);
    }

    protected List<DuplicateMatch> loadRequiredDuplicateMatches(String path, String name, String prerequisite) throws IOException {
        if (!Files.exists(Paths.get(path))) {
            System.out.println(name + " file not found: " + path);
            if (prerequisite != null) {
                System.out.println("Please run '" + prerequisite + "' first.");
            }
            return null;
        }
        System.out.println("Reading " + name.toLowerCase() + "...");
        return getFactory().loadDuplicateMatches(path);
    }

    protected void storeContacts(List<Contact> contacts, String path, String name) throws IOException {
        System.out.println("Storing " + contacts.size() + " " + name.toLowerCase() + " to " + Paths.get(path).toAbsolutePath() + "...");
        getFactory().storeContacts(contacts, path);
    }

    protected void storeResolutions(List<ContactResolution> resolutions, String path, String name) throws IOException {
        System.out.println("Exporting " + resolutions.size() + " " + name.toLowerCase() + " to " + Paths.get(path).toAbsolutePath() + "...");
        getFactory().storeResolutions(resolutions, path);
    }
}
