package org.kartofelkorb.model;

import java.util.Set;

public record DuplicateMatch(
    int groupId,
    Contact contact,
    Set<MatchReason> matchReasons
) {}
