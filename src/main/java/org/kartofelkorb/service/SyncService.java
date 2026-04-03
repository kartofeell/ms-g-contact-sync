package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;

/**
 * Interface for synchronization services.
 */
public interface SyncService {
    /**
     * Synchronizes contacts with the remote server.
     *
     * @param operations     the list of replication operations to perform
     * @param backupContacts the list of current remote contacts for conflict detection
     * @param in             input stream for user confirmation and conflict resolution
     * @param out            output stream for status messages
     * @return the list of resolutions applied during synchronization (e.g., from resolved conflicts)
     */
    List<ContactResolution> sync(List<ContactResolution> operations, List<Contact> backupContacts, InputStream in, PrintStream out);
}
