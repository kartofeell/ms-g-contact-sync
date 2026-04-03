package org.kartofelkorb.service;

import org.kartofelkorb.model.Contact;
import java.io.IOException;
import java.util.List;

public interface ContactReader {
    List<Contact> readAll() throws IOException;
}
