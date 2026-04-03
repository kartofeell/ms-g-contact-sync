package org.kartofelkorb.service;

import org.kartofelkorb.model.DuplicateMatch;
import java.io.IOException;
import java.util.List;

public interface DuplicateMatchReader {
    List<DuplicateMatch> readAll() throws IOException;
}
