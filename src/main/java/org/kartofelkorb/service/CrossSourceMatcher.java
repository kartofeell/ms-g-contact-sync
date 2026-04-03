package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;

import java.util.List;

public class CrossSourceMatcher {
    private final ContactMatcher contactMatcher;

    public CrossSourceMatcher(ContactMatcher contactMatcher) {
        this.contactMatcher = contactMatcher;
    }

    /**
     * Finds the index of the first contact in listB that matches contactA based on Name, Phone, or Email.
     * Returns -1 if no match is found.
     */
    public int findMatch(Contact contactA, List<Contact> listB) {
        for (int i = 0; i < listB.size(); i++) {
            Contact contactB = listB.get(i);
            if (contactMatcher.matches(contactA, contactB)) {
                return i;
            }
        }
        return -1;
    }
}
