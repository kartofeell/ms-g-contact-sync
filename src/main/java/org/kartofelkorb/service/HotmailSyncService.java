package org.kartofelkorb.service;

import com.microsoft.graph.serviceclient.GraphServiceClient;
import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.Operation;
import org.kartofelkorb.service.impl.GraphModelMapper;
import org.kartofelkorb.service.impl.InteractiveDuplicateMerger;

import java.io.InputStream;
import java.io.PrintStream;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class HotmailSyncService {
    private final GraphServiceClient graphClient;

    public HotmailSyncService(GraphServiceClient graphClient) {
        this.graphClient = graphClient;
    }

    public List<ContactResolution> sync(List<ContactResolution> operations, List<Contact> backupContacts, InputStream in, PrintStream out) {
        out.print("This is a potentially destructive operation. Are you sure you want to synchronize changes to Hotmail? (y/N): ");
        StringBuilder sb = new StringBuilder();
        try {
            int b;
            while ((b = in.read()) != -1) {
                if (b == '\n') break;
                if (b != '\r') sb.append((char) b);
            }
        } catch (Exception e) {
            // Ignore
        }
        String confirmation = sb.toString().trim().toLowerCase();
        
        if (!confirmation.equals("y") && !confirmation.equals("yes")) {
            out.println("Synchronization aborted.");
            return Collections.emptyList();
        }

        List<ContactResolution> hotmailOps = operations.stream()
                .filter(res -> "Hotmail".equals(res.contact().source()))
                .toList();

        Map<String, Contact> backupMap = backupContacts.stream()
                .collect(Collectors.toMap(Contact::id, c -> c));

        List<ContactResolution> resolvedConflicts = new ArrayList<>();
        InteractiveDuplicateMerger merger = new InteractiveDuplicateMerger(in, out);

        for (ContactResolution op : hotmailOps) {
            try {
                if (op.operation() == Operation.CREATE) {
                    com.microsoft.graph.models.Contact graphContact = GraphModelMapper.map(op.contact());
                    graphClient.me().contacts().post(graphContact);
                    out.println("Created contact: " + op.contact().displayName());
                } else if (op.operation() == Operation.UPDATE || op.operation() == Operation.DELETE) {
                    Contact backupContact = backupMap.get(op.contact().id());
                    if (backupContact == null) {
                        out.println("Warning: Contact with ID " + op.contact().id() + " not found in backup. Skipping " + op.operation());
                        continue;
                    }

                    OffsetDateTime backupTime = backupContact.lastModifiedDateTime();
                    OffsetDateTime opTime = op.contact().lastModifiedDateTime();

                    boolean timeMatches = false;
                    if (backupTime == null && opTime == null) {
                        timeMatches = true;
                    } else if (backupTime != null && opTime != null) {
                        timeMatches = backupTime.isEqual(opTime);
                    }

                    if (timeMatches) {
                        // Safe to apply
                        if (op.operation() == Operation.UPDATE) {
                            com.microsoft.graph.models.Contact graphContact = GraphModelMapper.map(op.contact());
                            graphClient.me().contacts().byContactId(op.contact().id()).patch(graphContact);
                            out.println("Updated contact: " + op.contact().displayName());
                        } else if (op.operation() == Operation.DELETE) {
                            graphClient.me().contacts().byContactId(op.contact().id()).delete();
                            out.println("Deleted contact: " + op.contact().displayName());
                        } else {
                            throw new IllegalStateException("Unknown Operation: " + op.operation());
                        }
                    } else {
                        // Conflict
                        out.println("Conflict detected for contact: " + op.contact().displayName() + " (ID: " + op.contact().id() + ")");
                        out.println("Server last modified: " + backupTime + ", Local last modified: " + opTime);
                        
                        // We use the merger to resolve. 
                        // Wrap backup and local into DuplicateMatch group.
                        List<DuplicateMatch> matchGroup = Arrays.asList(
                                new DuplicateMatch(1, backupContact, Collections.emptySet()),
                                new DuplicateMatch(1, op.contact(), Collections.emptySet())
                        );

                        List<ContactResolution> resolutions = merger.mergeDuplicates(matchGroup);
                        if (!resolutions.isEmpty()) {
                            // First resolution is usually UPDATE for the merged result
                            ContactResolution resolution = resolutions.get(0);
                            if (resolution.operation() == Operation.UPDATE) {
                                com.microsoft.graph.models.Contact graphContact = GraphModelMapper.map(resolution.contact());
                                graphClient.me().contacts().byContactId(resolution.contact().id()).patch(graphContact);
                                out.println("Applied resolved UPDATE to contact: " + resolution.contact().displayName());
                            } else {
                                throw new IllegalStateException("Unexpected Operation: " + resolution.operation());
                            }
                            resolvedConflicts.add(resolution);
                        } else {
                            out.println("Conflict resolution cancelled or skipped for " + op.contact().displayName());
                        }
                    }
                }
            } catch (Exception e) {
                out.println("Error processing operation " + op.operation() + " on contact " + op.contact().id() + ": " + e.getMessage());
                e.printStackTrace(out);
            }
        }

        return resolvedConflicts;
    }
}
