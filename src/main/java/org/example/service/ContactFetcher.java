package org.example.service;

import org.example.model.Contact;
import java.util.List;

public interface ContactFetcher {
    List<Contact> fetchAll();
}
