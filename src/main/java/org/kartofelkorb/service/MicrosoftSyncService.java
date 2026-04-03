package org.kartofelkorb.service;

import com.microsoft.graph.models.Contact;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.impl.GraphModelMapper;

import java.io.PrintStream;

/**
 * Sync service for Microsoft Contacts.
 */
public class MicrosoftSyncService extends AbstractSyncService {
    private final GraphServiceClient graphClient;
    private final GraphModelMapper mapper;

    public MicrosoftSyncService(GraphServiceClient graphClient, GraphModelMapper mapper) {
        super("Hotmail");
        this.graphClient = graphClient;
        this.mapper = mapper;
    }

    @Override
    protected void applyCreate(ContactResolution op, PrintStream out) throws Exception {
        Contact graphContact = mapper.map(op.contact());
        graphClient.me().contacts().post(graphContact);
        out.println("Created contact: " + op.contact().displayName());
    }

    @Override
    protected void applyUpdate(ContactResolution op, PrintStream out) throws Exception {
        Contact graphContact = mapper.map(op.contact());
        graphClient.me().contacts().byContactId(op.contact().id()).patch(graphContact);
        out.println("Updated contact: " + op.contact().displayName());
    }

    @Override
    protected void applyDelete(ContactResolution op, PrintStream out) throws Exception {
        graphClient.me().contacts().byContactId(op.contact().id()).delete();
        out.println("Deleted contact: " + op.contact().displayName());
    }

    @Override
    protected void applyResolvedUpdate(ContactResolution resolution, PrintStream out) throws Exception {
        applyUpdate(resolution, out);
    }
}
