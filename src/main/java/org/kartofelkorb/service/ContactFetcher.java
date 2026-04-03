package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;
import java.util.List;

public interface ContactFetcher {
    List<Contact> fetchAll();
}
