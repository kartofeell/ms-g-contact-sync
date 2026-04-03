package org.kartofelkorb.service;

import com.microsoft.graph.models.Contact;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.Operation;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MicrosoftSyncServiceTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private GraphServiceClient graphClient;

    private MicrosoftSyncService syncService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        syncService = new MicrosoftSyncService(graphClient, new org.kartofelkorb.service.impl.GraphModelMapper());
    }

    private org.kartofelkorb.model.Contact createContact(String id, String name, OffsetDateTime modified) {
        return new org.kartofelkorb.model.Contact(
                id, name, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null,
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList(), null, Collections.emptyList(),
                null, null, null,
                null, null, Collections.emptyList(), null, Collections.emptyList(),
                null, modified, "Hotmail"
        );
    }

    @Test
    void testSyncAborted() {
        ByteArrayInputStream in = new ByteArrayInputStream("n\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        List<ContactResolution> resolved = syncService.sync(Collections.emptyList(), Collections.emptyList(), in, new PrintStream(out));
        assertTrue(resolved.isEmpty());
        assertTrue(out.toString().contains("Synchronization aborted"));
    }

    @Test
    void testSyncCreate() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream("y\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        org.kartofelkorb.model.Contact localContact = createContact("1", "John", OffsetDateTime.now());
        ContactResolution op = new ContactResolution(Operation.CREATE, localContact);

        List<ContactResolution> resolved = syncService.sync(Collections.singletonList(op), Collections.emptyList(), in, new PrintStream(out));
        assertTrue(resolved.isEmpty()); // Creates aren't conflicts

        verify(graphClient.me().contacts(), times(1)).post(any(Contact.class));
    }

    @Test
    void testSyncUpdateWithNoConflict() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream("y\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        OffsetDateTime time = OffsetDateTime.now();
        org.kartofelkorb.model.Contact localContact = createContact("1", "John", time);
        org.kartofelkorb.model.Contact backupContact = createContact("1", "Old John", time);

        ContactResolution op = new ContactResolution(Operation.UPDATE, localContact);

        List<ContactResolution> resolved = syncService.sync(Collections.singletonList(op), Collections.singletonList(backupContact), in, new PrintStream(out));
        assertTrue(resolved.isEmpty());

        verify(graphClient.me().contacts().byContactId("1"), times(1)).patch(any(Contact.class));
    }

    @Test
    void testSyncDeleteWithNoConflict() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream("y\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        OffsetDateTime time = OffsetDateTime.now();
        org.kartofelkorb.model.Contact localContact = createContact("1", "John", time);
        org.kartofelkorb.model.Contact backupContact = createContact("1", "John", time);

        ContactResolution op = new ContactResolution(Operation.DELETE, localContact);

        List<ContactResolution> resolved = syncService.sync(Collections.singletonList(op), Collections.singletonList(backupContact), in, new PrintStream(out));
        assertTrue(resolved.isEmpty());

        verify(graphClient.me().contacts().byContactId("1"), times(1)).delete();
    }

    @Test
    void testSyncUpdateWithConflictAndResolve() throws Exception {
        // '1\n' means choose first option in merger prompt
        ByteArrayInputStream in = new ByteArrayInputStream("y\n1\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        OffsetDateTime serverTime = OffsetDateTime.now();
        OffsetDateTime localTime = serverTime.minusDays(1);
        
        org.kartofelkorb.model.Contact localContact = createContact("1", "John Local", localTime);
        org.kartofelkorb.model.Contact backupContact = createContact("1", "John Server", serverTime);

        ContactResolution op = new ContactResolution(Operation.UPDATE, localContact);

        List<ContactResolution> resolved = syncService.sync(Collections.singletonList(op), Collections.singletonList(backupContact), in, new PrintStream(out));
        
        assertEquals(1, resolved.size());
        assertEquals(Operation.UPDATE, resolved.get(0).operation());

        verify(graphClient.me().contacts().byContactId("1"), times(1)).patch(any(Contact.class));
    }
}
