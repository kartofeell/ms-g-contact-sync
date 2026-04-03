package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;
import java.util.List;
import java.io.IOException;

public interface ContactStorage {
    void store(List<Contact> contacts) throws IOException;
}
