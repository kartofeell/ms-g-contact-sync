package org.kartofelkorb.model;

public record AppConfig(
    String azureClientId,
    String googleClientId,
    String googleClientSecret,
    String hotmailCsvPath,
    String gmailCsvPath,
    String mergedCsvPath,
    String vcardPath,
    String duplicatesCsvPath
) {}
