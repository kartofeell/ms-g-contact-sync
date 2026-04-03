package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;

import java.util.ArrayList;
import java.util.List;

public class CrossSourceMatcher {

    /**
     * Finds the index of the first contact in listB that matches contactA based on Name, Phone, or Email.
     * Returns -1 if no match is found.
     */
    public int findMatch(Contact contactA, List<Contact> listB) {
        for (int i = 0; i < listB.size(); i++) {
            Contact contactB = listB.get(i);
            if (matches(contactA, contactB)) {
                return i;
            }
        }
        return -1;
    }

    private boolean matches(Contact c1, Contact c2) {
        if (nameMatches(c1, c2)) return true;
        if (phoneMatches(c1, c2)) return true;
        if (emailMatches(c1, c2)) return true;
        return false;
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
                if (e != null && !e.trim().isEmpty()) {
                    normalized.add(e.trim().toLowerCase());
                }
            }
        }
        return normalized;
    }
}
