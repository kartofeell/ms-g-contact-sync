package org.kartofeell.service;

import org.kartofeell.model.Contact;
import java.util.List;

public interface ContactFetcher {
    List<Contact> fetchAll();
}
