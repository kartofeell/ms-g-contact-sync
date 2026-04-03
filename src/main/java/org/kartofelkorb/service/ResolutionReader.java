package org.kartofelkorb.service;

import org.kartofelkorb.model.ContactResolution;

import java.io.IOException;
import java.util.List;

public interface ResolutionReader {
    List<ContactResolution> readAll() throws IOException;
}
