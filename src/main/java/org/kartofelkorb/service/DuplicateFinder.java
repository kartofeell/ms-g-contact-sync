package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;
import org.kartofelkorb.model.DuplicateMatch;

import java.util.List;

public interface DuplicateFinder {
    List<DuplicateMatch> findDuplicates(List<Contact> contacts);
}
