package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.Operation;
import org.kartofelkorb.service.impl.InteractiveDuplicateMerger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.PrintStream;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Base class for synchronization services, providing common conflict detection and resolution logic.
 */
public abstract class AbstractSyncService implements SyncService {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    private final String sourceName;

    protected AbstractSyncService(String sourceName) {
        this.sourceName = sourceName;
    }

    @Override
    public List<ContactResolution> sync(List<ContactResolution> operations, List<Contact> backupContacts, InputStream in, PrintStream out) {
        if (!confirmDestructiveOperation(in, out)) {
            out.println("Synchronization aborted.");
            return Collections.emptyList();
        }

        List<ContactResolution> filteredOps = operations.stream()
                .filter(res -> sourceName.equals(res.contact().source()))
                .toList();

        Map<String, Contact> backupMap = backupContacts.stream()
                .collect(Collectors.toMap(Contact::id, c -> c));

        List<ContactResolution> resolvedConflicts = new ArrayList<>();
        InteractiveDuplicateMerger merger = new InteractiveDuplicateMerger(in, out);

        for (ContactResolution op : filteredOps) {
            try {
                processOperation(op, backupMap, merger, resolvedConflicts, out);
            } catch (Exception e) {
                out.println("Error processing operation " + op.operation() + " on contact " + op.contact().id() + ": " + e.getMessage());
                logger.error("Error processing sync operation", e);
            }
        }

        return resolvedConflicts;
    }

    private boolean confirmDestructiveOperation(InputStream in, PrintStream out) {
        out.print("This is a potentially destructive operation. Are you sure you want to synchronize changes to " + sourceName + "? (y/N): ");
        StringBuilder sb = new StringBuilder();
        try {
            int b;
            while ((b = in.read()) != -1) {
                if (b == '\n') break;
                if (b != '\r') sb.append((char) b);
            }
        } catch (Exception e) {
            logger.warn("Failed to read user confirmation", e);
        }
        String confirmation = sb.toString().trim().toLowerCase();
        return confirmation.equals("y") || confirmation.equals("yes");
    }

    private void processOperation(ContactResolution op, Map<String, Contact> backupMap, InteractiveDuplicateMerger merger,
                                  List<ContactResolution> resolvedConflicts, PrintStream out) throws Exception {
        if (op.operation() == Operation.CREATE) {
            applyCreate(op, out);
        } else if (op.operation() == Operation.UPDATE || op.operation() == Operation.DELETE) {
            Contact backupContact = backupMap.get(op.contact().id());
            if (backupContact == null) {
                out.println("Warning: Contact with ID " + op.contact().id() + " not found in backup. Skipping " + op.operation());
                return;
            }

            if (isConflict(op.contact(), backupContact)) {
                handleConflict(op, backupContact, merger, resolvedConflicts, out);
            } else {
                if (op.operation() == Operation.UPDATE) {
                    applyUpdate(op, out);
                } else if (op.operation() == Operation.DELETE) {
                    applyDelete(op, out);
                }
            }
        }
    }

    private boolean isConflict(Contact localContact, Contact serverContact) {
        OffsetDateTime serverTime = serverContact.lastModifiedDateTime();
        OffsetDateTime localTime = localContact.lastModifiedDateTime();

        if (serverTime == null && localTime == null) {
            return false;
        } else if (serverTime != null && localTime != null) {
            return !serverTime.isEqual(localTime);
        }
        return true;
    }

    private void handleConflict(ContactResolution op, Contact backupContact, InteractiveDuplicateMerger merger,
                                List<ContactResolution> resolvedConflicts, PrintStream out) throws Exception {
        out.println("Conflict detected for contact: " + op.contact().displayName() + " (ID: " + op.contact().id() + ")");
        out.println("Server last modified: " + backupContact.lastModifiedDateTime() + ", Local last modified: " + op.contact().lastModifiedDateTime());

        List<DuplicateMatch> matchGroup = Arrays.asList(
                new DuplicateMatch(1, backupContact, Collections.emptySet()),
                new DuplicateMatch(1, op.contact(), Collections.emptySet())
        );

        List<ContactResolution> resolutions = merger.mergeDuplicates(matchGroup);
        if (!resolutions.isEmpty()) {
            ContactResolution resolution = resolutions.get(0);
            if (resolution.operation() == Operation.UPDATE) {
                applyResolvedUpdate(resolution, out);
                out.println("Applied resolved UPDATE to contact: " + resolution.contact().displayName());
            } else {
                throw new IllegalStateException("Unexpected resolution operation: " + resolution.operation());
            }
            resolvedConflicts.add(resolution);
        } else {
            out.println("Conflict resolution cancelled or skipped for " + op.contact().displayName());
        }
    }

    protected abstract void applyCreate(ContactResolution op, PrintStream out) throws Exception;

    protected abstract void applyUpdate(ContactResolution op, PrintStream out) throws Exception;

    protected abstract void applyDelete(ContactResolution op, PrintStream out) throws Exception;

    protected abstract void applyResolvedUpdate(ContactResolution resolution, PrintStream out) throws Exception;
}
