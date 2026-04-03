package org.kartofelkorb.service.impl;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.model.MatchReason;
import org.kartofelkorb.service.DuplicateFinder;

import java.util.*;

/**
 * Default implementation of {@link DuplicateFinder} that uses a Union-Find (Disjoint Set Union)
 * algorithm to group contacts that match each other.
 *
 * <p>The algorithm works in three main phases:
 * <ol>
 *   <li><b>Pairwise Matching:</b> Iterates through all distinct pairs of contacts. For each pair,
 *   it checks if they are similar (by name, phone, or email).</li>
 *   <li><b>Unioning:</b> When a match is found, the two contacts are "unioned" into the same set
 *   in the Union-Find structure. This handles transitive duplicates (e.g., if A matches B and B matches C,
 *   A, B, and C will end up in the same group). Path compression is used in the 'find' operation for efficiency.</li>
 *   <li><b>Grouping:</b> After all pairs are checked, contacts are grouped by their representative
 *   root parent. Any group containing more than one contact is exported as a duplicate set.</li>
 * </ol>
 */
public class DefaultDuplicateFinder implements DuplicateFinder {
    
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
                
                Set<MatchReason> reasons = collectMatchReasons(c1, c2);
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
    
    /**
     * Finds the root representative for an element with path compression.
     */
    private int find(int[] parent, int i) {
        if (parent[i] == i) {
            return i;
        }
        return parent[i] = find(parent, parent[i]);
    }
    
    /**
     * Unites two elements into the same disjoint set.
     */
    private void union(int[] parent, int i, int j) {
        int rootI = find(parent, i);
        int rootJ = find(parent, j);
        if (rootI != rootJ) {
            parent[rootI] = rootJ;
        }
    }
    
    private Set<MatchReason> collectMatchReasons(Contact c1, Contact c2) {
        Set<MatchReason> reasons = new HashSet<>();
        if (nameMatches(c1, c2)) reasons.add(MatchReason.NAME);
        if (phoneMatches(c1, c2)) reasons.add(MatchReason.PHONE);
        if (emailMatches(c1, c2)) reasons.add(MatchReason.EMAIL);
        return reasons;
    }

    private boolean nameMatches(Contact c1, Contact c2) {
        String name1 = normalizeName(c1);
        String name2 = normalizeName(c2);
        return !name1.isEmpty() && name1.equals(name2);
    }
    
    private String normalizeName(Contact c) {
        String name = c.displayName();
        if (name == null || name.isBlank()) {
            String first = c.givenName() == null ? "" : c.givenName();
            String last = c.surname() == null ? "" : c.surname();
            name = first + last;
        }
        return name.replaceAll("\\s+", "").toLowerCase();
    }
    
    private boolean phoneMatches(Contact c1, Contact c2) {
        List<String> phones1 = extractNormalizedPhones(c1);
        List<String> phones2 = extractNormalizedPhones(c2);
        
        for (String p1 : phones1) {
            String suffix1 = p1.length() >= 6 ? p1.substring(p1.length() - 6) : p1;
            for (String p2 : phones2) {
                String suffix2 = p2.length() >= 6 ? p2.substring(p2.length() - 6) : p2;
                if (!suffix1.isEmpty() && suffix1.equals(suffix2)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    private List<String> extractNormalizedPhones(Contact c) {
        List<String> rawPhones = new ArrayList<>();
        if (c.businessPhones() != null) rawPhones.addAll(c.businessPhones());
        if (c.homePhones() != null) rawPhones.addAll(c.homePhones());
        if (c.mobilePhone() != null) rawPhones.add(c.mobilePhone());
        
        List<String> normalized = new ArrayList<>();
        for (String p : rawPhones) {
            if (p != null) {
                String digits = p.replaceAll("\\D+", "");
                if (!digits.isEmpty()) {
                    normalized.add(digits);
                }
            }
        }
        return normalized;
    }
    
    private boolean emailMatches(Contact c1, Contact c2) {
        List<String> emails1 = normalizeEmails(c1.emailAddresses());
        List<String> emails2 = normalizeEmails(c2.emailAddresses());
        
        for (String e1 : emails1) {
            for (String e2 : emails2) {
                if (e1.equals(e2)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    private List<String> normalizeEmails(List<String> emails) {
        List<String> normalized = new ArrayList<>();
        if (emails != null) {
            for (String e : emails) {
                if (e != null && !e.isBlank()) {
                    normalized.add(e.replaceAll("\\s+", "").toLowerCase());
                }
            }
        }
        return normalized;
    }
}
