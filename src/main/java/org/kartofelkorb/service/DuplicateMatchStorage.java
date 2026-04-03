package org.kartofelkorb.service;

import org.kartofelkorb.model.DuplicateMatch;

import java.io.IOException;
import java.util.List;

public interface DuplicateMatchStorage {
    void store(List<DuplicateMatch> matches) throws IOException;
}
