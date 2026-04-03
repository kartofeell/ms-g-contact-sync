package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.MatchReason;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Utility class for matching contacts based on various criteria.
 */
public class ContactMatcher {

    public boolean matches(Contact c1, Contact c2) {
        return nameMatches(c1, c2) || phoneMatches(c1, c2) || emailMatches(c1, c2);
    }

    public Set<MatchReason> collectMatchReasons(Contact c1, Contact c2) {
        Set<MatchReason> reasons = new HashSet<>();
        if (nameMatches(c1, c2)) reasons.add(MatchReason.NAME);
        if (phoneMatches(c1, c2)) reasons.add(MatchReason.PHONE);
        if (emailMatches(c1, c2)) reasons.add(MatchReason.EMAIL);
        return reasons;
    }

    public boolean nameMatches(Contact c1, Contact c2) {
        String name1 = c1.normalizedName();
        String name2 = c2.normalizedName();
        return !name1.isEmpty() && name1.equals(name2);
    }

    public boolean phoneMatches(Contact c1, Contact c2) {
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

    public boolean emailMatches(Contact c1, Contact c2) {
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

    private List<String> extractNormalizedPhones(Contact c) {
        List<String> normalized = new ArrayList<>();
        for (String p : c.allPhones()) {
            if (p != null) {
                String digits = p.replaceAll("\\D+", "");
                if (!digits.isEmpty()) {
                    normalized.add(digits);
                }
            }
        }
        return normalized;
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
