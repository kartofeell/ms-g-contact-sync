package org.kartofelkorb;

import com.azure.identity.InteractiveBrowserCredential;
import com.azure.identity.InteractiveBrowserCredentialBuilder;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.service.ConfigLoader;
import org.kartofelkorb.service.impl.CsvContactStorage;
import org.kartofelkorb.service.impl.HotmailContactFetcher;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    private static final String CONFIG_FILE = "config.properties";

    public static void main(String[] args) {
        System.out.println("Starting Hotmail Contact Sync...");

        ConfigLoader configLoader = new ConfigLoader(CONFIG_FILE);
        AppConfig config;
        try {
            config = configLoader.load();
        } catch (IOException e) {
            System.err.println("Failed to load configuration from " + CONFIG_FILE);
            System.err.println("Make sure to create it from " + CONFIG_FILE + ".example");
            return;
        }

        if (config.azureClientId() == null || config.azureClientId().equals("YOUR_CLIENT_ID_HERE")) {
            System.err.println("Error: azure.client.id is not configured in " + CONFIG_FILE);
            return;
        }

        // Initialize credentials and graph client
        InteractiveBrowserCredential credential = new InteractiveBrowserCredentialBuilder()
                .clientId(config.azureClientId())
                .tenantId("consumers")
                .build();

        String[] scopes = new String[] {"Contacts.Read"};
        GraphServiceClient graphClient = new GraphServiceClient(credential, scopes);

        // Initialize services
        HotmailContactFetcher fetcher = new HotmailContactFetcher(graphClient);
        Path storagePath = Paths.get(config.storageCsvPath());
        CsvContactStorage storage = new CsvContactStorage(storagePath);

        try {
            System.out.println("Fetching contacts from Hotmail...");
            List<Contact> contacts = fetcher.fetchAll();
            System.out.println("Fetched " + contacts.size() + " contacts.");

            System.out.println("Storing contacts to " + storagePath.toAbsolutePath() + "...");
            storage.store(contacts);
            System.out.println("Done!");
        } catch (IOException e) {
            System.err.println("Failed to store contacts: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An error occurred: " + e.getMessage());
        }
    }
}
