package org.kartofelkorb.service;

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

import org.kartofelkorb.model.*;
import org.kartofelkorb.service.impl.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

/**
 * Factory for creating and configuring services and their dependencies.
 */
public class ServiceFactory {
    private static final Logger logger = LoggerFactory.getLogger(ServiceFactory.class);
    private final AppConfig config;

    public ServiceFactory(AppConfig config) {
        this.config = config;
    }

    public GraphServiceClient createMicrosoftGraphClient(String... extraScopes) {
        String clientId = config.azureClientId();
        if (clientId == null || clientId.equals("YOUR_CLIENT_ID_HERE")) {
            throw new RuntimeException("azure.client.id is not configured");
        }

        InteractiveBrowserCredential credential = new InteractiveBrowserCredentialBuilder()
                .clientId(clientId)
                .tenantId("consumers")
                .build();

        String[] scopes = new String[extraScopes.length + 1];
        scopes[0] = "Contacts.Read";
        System.arraycopy(extraScopes, 0, scopes, 1, extraScopes.length);

        return new GraphServiceClient(credential, scopes);
    }

    public PeopleService createGooglePeopleService() throws GeneralSecurityException, IOException {
        String clientId = config.googleClientId();
        String clientSecret = config.googleClientSecret();

        if (clientId == null || clientId.equals("YOUR_GOOGLE_CLIENT_ID_HERE") ||
            clientSecret == null || clientSecret.equals("YOUR_GOOGLE_CLIENT_SECRET_HERE")) {
            throw new RuntimeException("Google credentials are not properly configured");
        }

        JsonFactory jsonFactory = GsonFactory.getDefaultInstance();
        NetHttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                httpTransport, jsonFactory, clientId, clientSecret,
                Collections.singletonList(PeopleServiceScopes.CONTACTS))
                .setDataStoreFactory(new FileDataStoreFactory(new java.io.File("tokens")))
                .setAccessType("offline")
                .build();
        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
        Credential credential = new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");

        return new PeopleService.Builder(httpTransport, jsonFactory, credential)
                .setApplicationName("Hotmail and Gmail Contact Sync")
                .build();
    }

    public HotmailContactFetcher createMicrosoftFetcher(GraphServiceClient client) {
        return new HotmailContactFetcher(client);
    }

    public GmailContactFetcher createGoogleFetcher(PeopleService service) {
        return new GmailContactFetcher(service);
    }

    public CsvContactStorage createContactStorage(String path) {
        return new CsvContactStorage(Paths.get(path));
    }

    public CsvContactReader createContactReader(String path) {
        return new CsvContactReader(Paths.get(path));
    }

    public VCardContactStorage createVCardStorage(String path) {
        return new VCardContactStorage(Paths.get(path));
    }

    public DuplicateFinder createDuplicateFinder() {
        return new DefaultDuplicateFinder(createContactMatcher());
    }

    public ContactMatcher createContactMatcher() {
        return new ContactMatcher();
    }

    public DuplicateMatchStorage createDuplicateMatchStorage(String path) {
        return new CsvDuplicateMatchStorage(Paths.get(path));
    }

    public DuplicateMatchReader createDuplicateMatchReader(String path) {
        return new CsvDuplicateMatchReader(Paths.get(path));
    }

    public InteractiveDuplicateMerger createMerger() {
        return new InteractiveDuplicateMerger(System.in, System.out);
    }

    public ResolutionStorage createResolutionStorage(String path) {
        return new CsvResolutionStorage(Paths.get(path));
    }

    public ResolutionReader createResolutionReader(String path) {
        return new CsvResolutionReader(Paths.get(path));
    }

    public List<Contact> loadContacts(String path) throws IOException {
        return createContactReader(path).readAll();
    }

    public void storeContacts(List<Contact> contacts, String path) throws IOException {
        createContactStorage(path).store(contacts);
    }

    public List<ContactResolution> loadResolutions(String path) throws IOException {
        return createResolutionReader(path).readAll();
    }

    public void storeResolutions(List<ContactResolution> resolutions, String path) throws IOException {
        createResolutionStorage(path).store(resolutions);
    }

    public List<DuplicateMatch> loadDuplicateMatches(String path) throws IOException {
        return createDuplicateMatchReader(path).readAll();
    }

    public void storeDuplicateMatches(List<DuplicateMatch> matches, String path) throws IOException {
        createDuplicateMatchStorage(path).store(matches);
    }

    public CleanupService createCleanupService() {
        return new CleanupService(new ContactCleaner());
    }

    public ReplicationService createReplicationService() {
        return new ReplicationService(createContactMatcher());
    }

    public GraphModelMapper createMicrosoftMapper() {
        return new GraphModelMapper();
    }

    public GoogleModelMapper createGoogleMapper() {
        return new GoogleModelMapper();
    }

    public MicrosoftSyncService createMicrosoftSyncService(GraphServiceClient client) {
        return new MicrosoftSyncService(client, createMicrosoftMapper());
    }

    public GoogleSyncService createGoogleSyncService(PeopleService service) {
        return new GoogleSyncService(service, createGoogleMapper());
    }

    public AppConfig getConfig() {
        return config;
    }
}
