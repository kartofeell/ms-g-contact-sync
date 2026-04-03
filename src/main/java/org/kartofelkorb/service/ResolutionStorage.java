package org.kartofelkorb.service;

import org.kartofelkorb.model.ContactResolution;
import java.io.IOException;
import java.util.List;

public interface ResolutionStorage {
    void store(List<ContactResolution> resolutions) throws IOException;
}
