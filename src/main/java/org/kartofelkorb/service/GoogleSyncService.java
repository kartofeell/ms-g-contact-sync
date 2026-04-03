package org.kartofelkorb.service;

import com.google.api.services.people.v1.PeopleService;
import com.google.api.services.people.v1.model.Person;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.service.impl.GoogleModelMapper;

import java.io.PrintStream;

/**
 * Sync service for Google Contacts.
 */
public class GoogleSyncService extends AbstractSyncService {
    private final PeopleService peopleService;
    private final GoogleModelMapper mapper;

    public GoogleSyncService(PeopleService peopleService, GoogleModelMapper mapper) {
        super("Gmail");
        this.peopleService = peopleService;
        this.mapper = mapper;
    }

    @Override
    protected void applyCreate(ContactResolution op, PrintStream out) throws Exception {
        Person person = mapper.map(op.contact());
        peopleService.people().createContact(person).execute();
        out.println("Created contact: " + op.contact().displayName());
    }

    @Override
    protected void applyUpdate(ContactResolution op, PrintStream out) throws Exception {
        // Need to fetch current Person to get Etag
        Person currentPerson = peopleService.people().get(op.contact().id())
                .setPersonFields("metadata")
                .execute();
        Person updatePerson = mapper.map(op.contact());
        updatePerson.setEtag(currentPerson.getEtag());

        peopleService.people().updateContact(op.contact().id(), updatePerson)
                .setUpdatePersonFields("names,nicknames,emailAddresses,phoneNumbers,addresses,organizations,biographies,birthdays,relations,imClients")
                .execute();
        out.println("Updated contact: " + op.contact().displayName());
    }

    @Override
    protected void applyDelete(ContactResolution op, PrintStream out) throws Exception {
        peopleService.people().deleteContact(op.contact().id()).execute();
        out.println("Deleted contact: " + op.contact().displayName());
    }

    @Override
    protected void applyResolvedUpdate(ContactResolution resolution, PrintStream out) throws Exception {
        applyUpdate(resolution, out);
    }
}
