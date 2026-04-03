package org.kartofelkorb.model;

import java.util.Set;

public record DuplicateMatch(
    int groupId,
    String source,
    String id,
    Set<MatchReason> matchReasons
) {}
