package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.Operation;
import org.kartofelkorb.service.impl.InteractiveDuplicateMerger;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.stream.Collectors;

public class ReplicationService {
    private final ContactMatcher contactMatcher;

    public ReplicationService(ContactMatcher contactMatcher) {
        this.contactMatcher = contactMatcher;
    }

    private static class ContactState {
        Contact contact;
        Operation operation;

        ContactState(Contact contact, Operation operation) {
            this.contact = contact;
            this.operation = operation;
        }
    }

    public List<ContactResolution> replicate(List<Contact> allContacts, List<ContactResolution> resolutions, InputStream in, PrintStream out) {
        // 1. Build current state
        Map<String, ContactState> stateMap = new HashMap<>();
        for (Contact c : allContacts) {
            stateMap.put(c.id(), new ContactState(c, null));
        }

        for (ContactResolution res : resolutions) {
            Contact resContact = res.contact();
            if (resContact.id() != null && stateMap.containsKey(resContact.id())) {
                stateMap.put(resContact.id(), new ContactState(resContact, res.operation()));
            }
        }

        // 2. Partition by source
        List<ContactState> hotmailContacts = new ArrayList<>();
        List<ContactState> gmailContacts = new ArrayList<>();

        for (ContactState state : stateMap.values()) {
            if ("Hotmail".equalsIgnoreCase(state.contact.source())) {
                hotmailContacts.add(state);
            } else if ("Gmail".equalsIgnoreCase(state.contact.source())) {
                gmailContacts.add(state);
            }
        }

        // 3. Match Hotmail to Gmail
        CrossSourceMatcher matcher = new CrossSourceMatcher(contactMatcher);
        List<ContactResolution> output = new ArrayList<>();
        InteractiveDuplicateMerger merger = new InteractiveDuplicateMerger(in, out);

        Set<String> matchedGmailIds = new HashSet<>();

        for (ContactState hState : hotmailContacts) {
            Contact hContact = hState.contact;
            List<Contact> gContactsOnly = gmailContacts.stream().map(g -> g.contact).collect(Collectors.toList());
            
            int matchIndex = matcher.findMatch(hContact, gContactsOnly);

            if (matchIndex != -1) {
                ContactState gState = gmailContacts.get(matchIndex);
                matchedGmailIds.add(gState.contact.id());

                handleMatch(hState, gState, output, merger);
            } else {
                handleUnmatched(hState, "Gmail", output);
            }
        }

        // 4. Handle unmatched Gmail contacts
        for (ContactState gState : gmailContacts) {
            if (!matchedGmailIds.contains(gState.contact.id())) {
                handleUnmatched(gState, "Hotmail", output);
            }
        }

        return output;
    }

    private void handleMatch(ContactState stateA, ContactState stateB, List<ContactResolution> output, InteractiveDuplicateMerger merger) {
        boolean aDeleted = stateA.operation == Operation.DELETE;
        boolean bDeleted = stateB.operation == Operation.DELETE;

        if (aDeleted || bDeleted) {
            // If either is deleted, delete both (if they exist in their respective sources, meaning they have IDs)
            if (stateA.contact.id() != null) {
                output.add(new ContactResolution(Operation.DELETE, stateA.contact));
            }
            if (stateB.contact.id() != null) {
                output.add(new ContactResolution(Operation.DELETE, stateB.contact));
            }
        } else {
            // Neither is deleted
            Contact a = stateA.contact;
            Contact b = stateB.contact;

            if (areContactsDataEqual(a, b)) {
                // If they are identical data-wise, just preserve any UPDATE operations from cleanup
                if (stateA.operation == Operation.UPDATE) {
                    output.add(new ContactResolution(Operation.UPDATE, a));
                }
                if (stateB.operation == Operation.UPDATE) {
                    output.add(new ContactResolution(Operation.UPDATE, b));
                }
            } else {
                // They differ, run interactive merge
                DuplicateMatch matchA = new DuplicateMatch(1, a, Collections.emptySet());
                DuplicateMatch matchB = new DuplicateMatch(1, b, Collections.emptySet());
                List<ContactResolution> mergeResult = merger.mergeDuplicates(Arrays.asList(matchA, matchB));

                if (!mergeResult.isEmpty()) {
                    // The first resolution in mergeResult is UPDATE with the merged contact data
                    Contact mergedData = mergeResult.get(0).contact();

                    // Apply merged data to A
                    Contact updatedA = copyData(mergedData, a.id(), a.source());
                    output.add(new ContactResolution(Operation.UPDATE, updatedA));

                    // Apply merged data to B
                    Contact updatedB = copyData(mergedData, b.id(), b.source());
                    output.add(new ContactResolution(Operation.UPDATE, updatedB));
                } else {
                    // Merge was cancelled, keep original updates if any
                    if (stateA.operation == Operation.UPDATE) output.add(new ContactResolution(Operation.UPDATE, a));
                    if (stateB.operation == Operation.UPDATE) output.add(new ContactResolution(Operation.UPDATE, b));
                }
            }
        }
    }

    private void handleUnmatched(ContactState state, String targetSource, List<ContactResolution> output) {
        if (state.operation == Operation.DELETE) {
            output.add(new ContactResolution(Operation.DELETE, state.contact));
        } else {
            if (state.operation == Operation.UPDATE) {
                output.add(new ContactResolution(Operation.UPDATE, state.contact));
            }
            // Create in the other source
            Contact newContact = copyData(state.contact, null, targetSource);
            output.add(new ContactResolution(Operation.CREATE, newContact));
        }
    }

    private Contact copyData(Contact sourceData, String id, String source) {
        return sourceData.toBuilder()
                .id(id)
                .source(source)
                .build();
    }

    private boolean areContactsDataEqual(Contact c1, Contact c2) {
        Contact c1Norm = normalizeForComparison(c1);
        Contact c2Norm = normalizeForComparison(c2);
        return c1Norm.equals(c2Norm);
    }

    private Contact normalizeForComparison(Contact c) {
        // Create a copy with null ID, Source, and Dates to compare data fields only
        return c.toBuilder()
                .id(null)
                .createdDateTime(null)
                .lastModifiedDateTime(null)
                .source(null)
                .build();
    }
}
