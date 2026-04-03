package org.kartofelkorb.service.impl;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.MatchReason;
import org.kartofelkorb.service.ContactMatcher;
import org.kartofelkorb.service.DuplicateFinder;

import java.util.*;

/**
 * Default implementation of {@link DuplicateFinder} that uses a Union-Find (Disjoint Set Union)
 * algorithm to group contacts that match each other.
 */
public class DefaultDuplicateFinder implements DuplicateFinder {
    private final ContactMatcher contactMatcher;

    public DefaultDuplicateFinder(ContactMatcher contactMatcher) {
        this.contactMatcher = contactMatcher;
    }

    @Override
    public List<DuplicateMatch> findDuplicates(List<Contact> contacts) {
        int n = contacts.size();
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
        }
        
        Map<Integer, Set<MatchReason>> matchReasons = new HashMap<>();
        for (int i = 0; i < n; i++) {
            matchReasons.put(i, new TreeSet<>());
        }

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                Contact c1 = contacts.get(i);
                Contact c2 = contacts.get(j);
                
                if (!java.util.Objects.equals(c1.source(), c2.source())) {
                    continue;
                }
                
                Set<MatchReason> reasons = contactMatcher.collectMatchReasons(c1, c2);
                if (!reasons.isEmpty()) {
                    union(parent, i, j);
                    matchReasons.get(i).addAll(reasons);
                    matchReasons.get(j).addAll(reasons);
                }
            }
        }
        
        Map<Integer, List<Integer>> groups = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = find(parent, i);
            groups.computeIfAbsent(root, k -> new ArrayList<>()).add(i);
        }
        
        List<DuplicateMatch> matches = new ArrayList<>();
        int groupId = 1;
        
        for (List<Integer> group : groups.values()) {
            if (group.size() > 1) {
                int currentGroupId = groupId++;
                for (int index : group) {
                    matches.add(new DuplicateMatch(
                        currentGroupId,
                        contacts.get(index),
                        matchReasons.get(index)
                    ));
                }
            }
        }
        
        return matches;
    }
    
    private int find(int[] parent, int i) {
        if (parent[i] == i) {
            return i;
        }
        return parent[i] = find(parent, parent[i]);
    }
    
    private void union(int[] parent, int i, int j) {
        int rootI = find(parent, i);
        int rootJ = find(parent, j);
        if (rootI != rootJ) {
            parent[rootI] = rootJ;
        }
    }
}
