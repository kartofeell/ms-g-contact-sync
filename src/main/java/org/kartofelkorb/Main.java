package org.kartofelkorb;

import com.azure.identity.InteractiveBrowserCredential;
import com.azure.identity.InteractiveBrowserCredentialBuilder;
import com.microsoft.graph.serviceclient.GraphServiceClient;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;
import com.google.api.services.people.v1.PeopleService;
import com.google.api.services.people.v1.PeopleServiceScopes;

import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.ConfigLoader;
import org.kartofelkorb.service.impl.CsvContactStorage;
import org.kartofelkorb.service.impl.HotmailContactFetcher;
import org.kartofelkorb.service.impl.GmailContactFetcher;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "contact-sync", mixinStandardHelpOptions = true, version = "1.0",
        description = "Fetches contacts from Hotmail and/or Gmail and stores them in CSV format.")
public class Main implements Callable<Integer> {
    private static final String CONFIG_FILE = "config.properties";

    @Option(names = {"--hotmail"}, description = "Fetch Hotmail contacts only")
    boolean hotmail;

    @Option(names = {"--gmail"}, description = "Fetch Gmail contacts only")
    boolean gmail;

    @Option(names = {"--both"}, description = "Fetch both Hotmail and Gmail contacts")
    boolean both;

    @Option(names = {"--contactenate"}, description = "Contactenate previously fetched contacts from both sources")
    boolean contactenate;

    @Option(names = {"--vcard"}, description = "Convert contactenated CSV to VCard format")
    boolean vcard;

    @Option(names = {"--find-duplicates"}, description = "Find duplicates in the contactenated contacts CSV")
    boolean findDuplicates;

    @Option(names = {"--merge-duplicates"}, description = "Interactively merge found duplicates")
    boolean mergeDuplicates;

    @Option(names = {"--cleanup"}, description = "Clean up whitespaces from contacts and merge with resolutions")
    boolean cleanup;

    @Option(names = {"--replicate"}, description = "Replicate contacts across sources")
    boolean replicate;

    @Option(names = {"--sync-hotmail"}, description = "Synchronize replication operations with Hotmail server")
    boolean syncHotmail;

    @Option(names = {"--sync-gmail"}, description = "Synchronize replication operations with GMail server")
    boolean syncGmail;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Main()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() throws Exception {
        if (!hotmail && !gmail && !both && !contactenate && !vcard && !findDuplicates && !mergeDuplicates && !cleanup && !replicate && !syncHotmail && !syncGmail) {
            System.out.println("Please specify what to fetch: --hotmail, --gmail, --both, --contactenate, --vcard, --find-duplicates, --merge-duplicates, --cleanup, --replicate, --sync-hotmail, or --sync-gmail");
            return 1;
        }

        boolean fetchHotmail = hotmail || both;
        boolean fetchGmail = gmail || both;

        ConfigLoader configLoader = new ConfigLoader(CONFIG_FILE);
        AppConfig config;
        try {
            config = configLoader.load();
        } catch (IOException e) {
            System.err.println("Failed to load configuration from " + CONFIG_FILE);
            System.err.println("Make sure to create it from " + CONFIG_FILE + ".example");
            return 1;
        }

        if (fetchHotmail) {
            runHotmailSync(config);
        }

        if (fetchGmail) {
            runGmailSync(config);
        }

        if (contactenate) {
            runContactenate(config);
        }

        if (vcard) {
            runVcardExport(config);
        }

        if (findDuplicates) {
            runFindDuplicates(config);
        }

        if (mergeDuplicates) {
            runMergeDuplicates(config);
        }

        if (cleanup) {
            runCleanup(config);
        }

        if (replicate) {
            runReplication(config);
        }

        if (syncHotmail) {
            runSyncHotmail(config);
        }

        if (syncGmail) {
            runSyncGmail(config);
        }

        return 0;
    }


    private void runHotmailSync(AppConfig config) {
        System.out.println("Starting Hotmail Contact Sync...");
        if (config.azureClientId() == null || config.azureClientId().equals("YOUR_CLIENT_ID_HERE")) {
            System.err.println("Error: azure.client.id is not configured in " + CONFIG_FILE);
            return;
        }

        try {
            // Initialize credentials and graph client
            InteractiveBrowserCredential credential = new InteractiveBrowserCredentialBuilder()
                    .clientId(config.azureClientId())
                    .tenantId("consumers")
                    .build();

            String[] scopes = new String[] {"Contacts.Read"};
            GraphServiceClient graphClient = new GraphServiceClient(credential, scopes);

            // Initialize services
            HotmailContactFetcher fetcher = new HotmailContactFetcher(graphClient);
            Path storagePath = Paths.get(config.hotmailCsvPath());
            CsvContactStorage storage = new CsvContactStorage(storagePath);

            System.out.println("Fetching contacts from Hotmail...");
            List<Contact> contacts = fetcher.fetchAll();
            System.out.println("Fetched " + contacts.size() + " Hotmail contacts.");

            System.out.println("Storing contacts to " + storagePath.toAbsolutePath() + "...");
            storage.store(contacts);
            System.out.println("Hotmail Sync Done!");
        } catch (Exception e) {
            System.err.println("An error occurred during Hotmail sync: " + e.getMessage());
        }
    }

    private void runGmailSync(AppConfig config) {
        System.out.println("Starting Gmail Contact Sync...");
        if (config.googleClientId() == null || config.googleClientId().equals("YOUR_GOOGLE_CLIENT_ID_HERE") ||
            config.googleClientSecret() == null || config.googleClientSecret().equals("YOUR_GOOGLE_CLIENT_SECRET_HERE")) {
            System.err.println("Error: Google credentials are not properly configured in " + CONFIG_FILE);
            return;
        }

        try {
            JsonFactory jsonFactory = GsonFactory.getDefaultInstance();
            NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();
            
            GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                    httpTransport, jsonFactory, config.googleClientId(), config.googleClientSecret(),
                    Collections.singletonList(PeopleServiceScopes.CONTACTS))
                    .setDataStoreFactory(new FileDataStoreFactory(new java.io.File("tokens")))
                    .setAccessType("offline")
                    .build();
            LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
            Credential credential = new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");

            PeopleService peopleService = new PeopleService.Builder(httpTransport, jsonFactory, credential)
                    .setApplicationName("Hotmail and Gmail Contact Sync")
                    .build();

            GmailContactFetcher fetcher = new GmailContactFetcher(peopleService);
            Path storagePath = Paths.get(config.gmailCsvPath());
            CsvContactStorage storage = new CsvContactStorage(storagePath);

            System.out.println("Fetching contacts from Gmail...");
            List<Contact> contacts = fetcher.fetchAll();
            System.out.println("Fetched " + contacts.size() + " Gmail contacts.");

            System.out.println("Storing contacts to " + storagePath.toAbsolutePath() + "...");
            storage.store(contacts);
            System.out.println("Gmail Sync Done!");
        } catch (Exception e) {
            System.err.println("An error occurred during Gmail sync: " + e.getMessage());
        }
    }

    private void runContactenate(AppConfig config) {
        System.out.println("Starting Contact Contactenate...");
        try {
            List<Contact> allContacts = new java.util.ArrayList<>();
            
            Path hotmailPath = Paths.get(config.hotmailCsvPath());
            if (java.nio.file.Files.exists(hotmailPath)) {
                System.out.println("Reading Hotmail contacts...");
                org.kartofelkorb.service.impl.CsvContactReader reader = new org.kartofelkorb.service.impl.CsvContactReader(hotmailPath);
                List<Contact> hotmailContacts = reader.readAll();
                for (Contact c : hotmailContacts) {
                    allContacts.add(c.withSource("Hotmail"));
                }
            } else {
                System.out.println("Hotmail contacts file not found: " + config.hotmailCsvPath());
            }

            Path gmailPath = Paths.get(config.gmailCsvPath());
            if (java.nio.file.Files.exists(gmailPath)) {
                System.out.println("Reading Gmail contacts...");
                org.kartofelkorb.service.impl.CsvContactReader reader = new org.kartofelkorb.service.impl.CsvContactReader(gmailPath);
                List<Contact> gmailContacts = reader.readAll();
                for (Contact c : gmailContacts) {
                    allContacts.add(c.withSource("Gmail"));
                }
            } else {
                System.out.println("Gmail contacts file not found: " + config.gmailCsvPath());
            }

            Path contactenatedPath = Paths.get(config.contactenatedCsvPath());
            System.out.println("Storing " + allContacts.size() + " contactenated contacts to " + contactenatedPath.toAbsolutePath() + "...");
            CsvContactStorage storage = new CsvContactStorage(contactenatedPath);
            storage.store(allContacts);
            System.out.println("Contactenate Done!");
        } catch (Exception e) {
            System.err.println("An error occurred during contactenate: " + e.getMessage());
        }
    }

    private void runVcardExport(AppConfig config) {
        System.out.println("Starting VCard Export...");
        try {
            Path contactenatedPath = Paths.get(config.contactenatedCsvPath());
            if (!java.nio.file.Files.exists(contactenatedPath)) {
                System.out.println("Contactenated contacts file not found: " + config.contactenatedCsvPath());
                System.out.println("Please run --contactenate first.");
                return;
            }

            System.out.println("Reading contactenated contacts...");
            org.kartofelkorb.service.impl.CsvContactReader reader = new org.kartofelkorb.service.impl.CsvContactReader(contactenatedPath);
            List<Contact> contacts = reader.readAll();

            Path vcardPath = Paths.get(config.vcardPath());
            System.out.println("Exporting " + contacts.size() + " contacts to VCard format at " + vcardPath.toAbsolutePath() + "...");
            org.kartofelkorb.service.impl.VCardContactStorage storage = new org.kartofelkorb.service.impl.VCardContactStorage(vcardPath);
            storage.store(contacts);
            System.out.println("VCard Export Done!");
        } catch (Exception e) {
            System.err.println("An error occurred during VCard export: " + e.getMessage());
        }
    }

    private void runFindDuplicates(AppConfig config) {
        System.out.println("Starting Find Duplicates...");
        try {
            Path contactenatedPath = Paths.get(config.contactenatedCsvPath());
            if (!java.nio.file.Files.exists(contactenatedPath)) {
                System.out.println("Contactenated contacts file not found: " + config.contactenatedCsvPath());
                System.out.println("Please run --contactenate first.");
                return;
            }

            System.out.println("Reading contactenated contacts...");
            org.kartofelkorb.service.impl.CsvContactReader reader = new org.kartofelkorb.service.impl.CsvContactReader(contactenatedPath);
            List<Contact> contacts = reader.readAll();

            System.out.println("Finding duplicates...");
            org.kartofelkorb.service.DuplicateFinder finder = new org.kartofelkorb.service.impl.DefaultDuplicateFinder();
            List<org.kartofelkorb.model.DuplicateMatch> matches = finder.findDuplicates(contacts);

            Path duplicatesPath = Paths.get(config.duplicatesCsvPath());
            System.out.println("Exporting " + matches.size() + " duplicate matches to " + duplicatesPath.toAbsolutePath() + "...");
            org.kartofelkorb.service.DuplicateMatchStorage storage = new org.kartofelkorb.service.impl.CsvDuplicateMatchStorage(duplicatesPath);
            storage.store(matches);
            System.out.println("Find Duplicates Done!");
        } catch (Exception e) {
            System.err.println("An error occurred during find duplicates: " + e.getMessage());
        }
    }

    private void runMergeDuplicates(AppConfig config) {
        System.out.println("Starting Interactive Duplicate Merge...");
        try {
            Path duplicatesPath = Paths.get(config.duplicatesCsvPath());
            if (!java.nio.file.Files.exists(duplicatesPath)) {
                System.out.println("Duplicates file not found: " + config.duplicatesCsvPath());
                System.out.println("Please run --find-duplicates first.");
                return;
            }

            System.out.println("Reading duplicates from " + duplicatesPath.toAbsolutePath() + "...");
            org.kartofelkorb.service.DuplicateMatchReader reader = new org.kartofelkorb.service.impl.CsvDuplicateMatchReader(duplicatesPath);
            List<org.kartofelkorb.model.DuplicateMatch> matches = reader.readAll();

            if (matches.isEmpty()) {
                System.out.println("No duplicates found to merge.");
                return;
            }

            org.kartofelkorb.service.impl.InteractiveDuplicateMerger merger = new org.kartofelkorb.service.impl.InteractiveDuplicateMerger(System.in, System.out);
            List<org.kartofelkorb.model.ContactResolution> resolutions = merger.mergeDuplicates(matches);

            if (resolutions.isEmpty()) {
                System.out.println("No merges were performed.");
                return;
            }

            Path resolutionsPath = Paths.get(config.mergedResolutionsCsvPath());
            System.out.println("Exporting " + resolutions.size() + " resolution operations to " + resolutionsPath.toAbsolutePath() + "...");
            org.kartofelkorb.service.ResolutionStorage storage = new org.kartofelkorb.service.impl.CsvResolutionStorage(resolutionsPath);
            storage.store(resolutions);
            System.out.println("Interactive Duplicate Merge Done!");
        } catch (Exception e) {
            System.err.println("An error occurred during duplicate merge: " + e.getMessage());
        }
    }

    private void runCleanup(AppConfig config) {
        System.out.println("Starting Cleanup...");
        try {
            Path contactenatedPath = Paths.get(config.contactenatedCsvPath());
            if (!java.nio.file.Files.exists(contactenatedPath)) {
                System.out.println("Contactenated contacts file not found: " + config.contactenatedCsvPath());
                System.out.println("Please run --contactenate first.");
                return;
            }

            System.out.println("Reading contactenated contacts...");
            org.kartofelkorb.service.ContactReader contactReader = new org.kartofelkorb.service.impl.CsvContactReader(contactenatedPath);
            List<Contact> contacts = contactReader.readAll();

            List<org.kartofelkorb.model.ContactResolution> resolutions = new java.util.ArrayList<>();
            Path resolutionsPath = Paths.get(config.mergedResolutionsCsvPath());
            if (java.nio.file.Files.exists(resolutionsPath)) {
                System.out.println("Reading merged resolutions...");
                org.kartofelkorb.service.ResolutionReader resolutionReader = new org.kartofelkorb.service.impl.CsvResolutionReader(resolutionsPath);
                resolutions = resolutionReader.readAll();
            } else {
                System.out.println("No merged resolutions file found. Proceeding with contacts only.");
            }

            System.out.println("Performing cleanup...");
            org.kartofelkorb.service.ContactCleaner cleaner = new org.kartofelkorb.service.ContactCleaner();
            org.kartofelkorb.service.CleanupService cleanupService = new org.kartofelkorb.service.CleanupService(cleaner);
            
            List<org.kartofelkorb.model.ContactResolution> cleanupOutput = cleanupService.performCleanup(contacts, resolutions);

            Path cleanupPath = Paths.get(config.cleanupCsvPath());
            System.out.println("Exporting " + cleanupOutput.size() + " cleanup operations to " + cleanupPath.toAbsolutePath() + "...");
            org.kartofelkorb.service.ResolutionStorage storage = new org.kartofelkorb.service.impl.CsvResolutionStorage(cleanupPath);
            storage.store(cleanupOutput);
            
            System.out.println("Cleanup Done!");
        } catch (Exception e) {
            System.err.println("An error occurred during cleanup: " + e.getMessage());
        }
    }

    private void runReplication(AppConfig config) {
        System.out.println("Starting Replication...");
        try {
            Path contactenatedPath = Paths.get(config.contactenatedCsvPath());
            if (!java.nio.file.Files.exists(contactenatedPath)) {
                System.out.println("Contactenated contacts file not found: " + config.contactenatedCsvPath());
                System.out.println("Please run --contactenate first.");
                return;
            }

            System.out.println("Reading contactenated contacts...");
            org.kartofelkorb.service.ContactReader contactReader = new org.kartofelkorb.service.impl.CsvContactReader(contactenatedPath);
            List<Contact> contacts = contactReader.readAll();

            Path cleanupPath = Paths.get(config.cleanupCsvPath());
            List<org.kartofelkorb.model.ContactResolution> resolutions = new java.util.ArrayList<>();
            if (java.nio.file.Files.exists(cleanupPath)) {
                System.out.println("Reading cleaned up contacts...");
                org.kartofelkorb.service.ResolutionReader resolutionReader = new org.kartofelkorb.service.impl.CsvResolutionReader(cleanupPath);
                resolutions = resolutionReader.readAll();
            } else {
                System.out.println("No cleanup contacts file found. Proceeding without cleanup operations.");
            }

            System.out.println("Performing replication matching...");
            org.kartofelkorb.service.ReplicationService replicationService = new org.kartofelkorb.service.ReplicationService();
            List<org.kartofelkorb.model.ContactResolution> operations = replicationService.replicate(contacts, resolutions, System.in, System.out);

            Path replicationPath = Paths.get(config.replicationCsvPath());
            System.out.println("Exporting " + operations.size() + " replication operations to " + replicationPath.toAbsolutePath() + "...");
            org.kartofelkorb.service.ResolutionStorage storage = new org.kartofelkorb.service.impl.CsvResolutionStorage(replicationPath);
            storage.store(operations);
            
            System.out.println("Replication Done!");
        } catch (Exception e) {
            System.err.println("An error occurred during replication: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void runSyncHotmail(AppConfig config) {
        System.out.println("Starting Hotmail Synchronization...");
        if (config.azureClientId() == null || config.azureClientId().equals("YOUR_CLIENT_ID_HERE")) {
            System.err.println("Error: azure.client.id is not configured in " + CONFIG_FILE);
            return;
        }

        try {
            InteractiveBrowserCredential credential = new InteractiveBrowserCredentialBuilder()
                    .clientId(config.azureClientId())
                    .tenantId("consumers")
                    .build();

            String[] scopes = new String[] {"Contacts.ReadWrite"};
            GraphServiceClient graphClient = new GraphServiceClient(credential, scopes);

            System.out.println("Fetching backup of Hotmail contacts...");
            HotmailContactFetcher fetcher = new HotmailContactFetcher(graphClient);
            List<Contact> backupContacts = fetcher.fetchAll();

            Path replicationPath = Paths.get(config.replicationCsvPath());
            if (!java.nio.file.Files.exists(replicationPath)) {
                System.out.println("Replication file not found: " + config.replicationCsvPath());
                return;
            }

            org.kartofelkorb.service.ResolutionReader reader = new org.kartofelkorb.service.impl.CsvResolutionReader(replicationPath);
            List<org.kartofelkorb.model.ContactResolution> operations = reader.readAll();

            org.kartofelkorb.service.HotmailSyncService syncService = new org.kartofelkorb.service.HotmailSyncService(graphClient);
            List<org.kartofelkorb.model.ContactResolution> resolvedConflicts = syncService.sync(operations, backupContacts, System.in, System.out);

            Path resolutionsPath = Paths.get(config.hotmailSyncResolutionsCsvPath());
            System.out.println("Saving resolved conflicts to " + resolutionsPath.toAbsolutePath() + "...");
            org.kartofelkorb.service.ResolutionStorage storage = new org.kartofelkorb.service.impl.CsvResolutionStorage(resolutionsPath);
            storage.store(resolvedConflicts);
        } catch (Exception e) {
            System.err.println("An error occurred during Hotmail synchronization: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void runSyncGmail(AppConfig config) {
        System.out.println("Starting Gmail Synchronization...");
        if (config.googleClientId() == null || config.googleClientId().equals("YOUR_GOOGLE_CLIENT_ID_HERE") ||
            config.googleClientSecret() == null || config.googleClientSecret().equals("YOUR_GOOGLE_CLIENT_SECRET_HERE")) {
            System.err.println("Error: Google credentials are not properly configured in " + CONFIG_FILE);
            return;
        }

        try {
            JsonFactory jsonFactory = GsonFactory.getDefaultInstance();
            NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();
            
            GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                    httpTransport, jsonFactory, config.googleClientId(), config.googleClientSecret(),
                    Collections.singletonList(PeopleServiceScopes.CONTACTS))
                    .setDataStoreFactory(new FileDataStoreFactory(new java.io.File("tokens")))
                    .setAccessType("offline")
                    .build();
            LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
            Credential credential = new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");

            PeopleService peopleService = new PeopleService.Builder(httpTransport, jsonFactory, credential)
                    .setApplicationName("Hotmail and Gmail Contact Sync")
                    .build();

            System.out.println("Fetching backup of Gmail contacts...");
            GmailContactFetcher fetcher = new GmailContactFetcher(peopleService);
            List<Contact> backupContacts = fetcher.fetchAll();

            Path replicationPath = Paths.get(config.replicationCsvPath());
            if (!java.nio.file.Files.exists(replicationPath)) {
                System.out.println("Replication file not found: " + config.replicationCsvPath());
                return;
            }

            org.kartofelkorb.service.ResolutionReader reader = new org.kartofelkorb.service.impl.CsvResolutionReader(replicationPath);
            List<org.kartofelkorb.model.ContactResolution> operations = reader.readAll();

            org.kartofelkorb.service.GmailSyncService syncService = new org.kartofelkorb.service.GmailSyncService(peopleService);
            List<org.kartofelkorb.model.ContactResolution> resolvedConflicts = syncService.sync(operations, backupContacts, System.in, System.out);

            Path resolutionsPath = Paths.get(config.gmailSyncResolutionsCsvPath());
            System.out.println("Saving resolved conflicts to " + resolutionsPath.toAbsolutePath() + "...");
            org.kartofelkorb.service.ResolutionStorage storage = new org.kartofelkorb.service.impl.CsvResolutionStorage(resolutionsPath);
            storage.store(resolvedConflicts);
        } catch (Exception e) {
            System.err.println("An error occurred during Gmail synchronization: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
