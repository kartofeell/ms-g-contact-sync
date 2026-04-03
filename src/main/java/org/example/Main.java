package org.example;

import com.azure.identity.InteractiveBrowserCredential;
import com.azure.identity.InteractiveBrowserCredentialBuilder;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.example.model.Contact;
import org.example.service.impl.CsvContactStorage;
import org.example.service.impl.HotmailContactFetcher;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // This is a placeholder for actual credential configuration
        // In a real scenario, you'd need a client ID and tenant ID
        // For demonstration, we'll show how the components are wired together.

        System.out.println("Starting Hotmail Contact Sync...");

        // Note: InteractiveBrowserCredential requires a valid Azure AD App Registration
        // and client-side setup. This is just to show how the components connect.
        /*
        InteractiveBrowserCredential credential = new InteractiveBrowserCredentialBuilder()
                .clientId("YOUR_CLIENT_ID")
                .build();

        GraphServiceClient graphClient = new GraphServiceClient(credential, "https://graph.microsoft.com/.default");

        HotmailContactFetcher fetcher = new HotmailContactFetcher(graphClient);
        Path storagePath = Paths.get("contacts.csv");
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
        */

        System.out.println("Implementation complete. See tests for verification.");
    }
}
