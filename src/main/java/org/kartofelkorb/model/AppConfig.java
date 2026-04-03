package org.kartofelkorb.model;

public record AppConfig(
    String azureClientId,
    String googleClientId,
    String googleClientSecret,
    String hotmailCsvPath,
    String gmailCsvPath,
    String contactenatedCsvPath,
    String vcardPath,
    String duplicatesCsvPath,
    String mergedResolutionsCsvPath,
    String cleanupCsvPath,
    String replicationCsvPath,
    String hotmailSyncResolutionsCsvPath,
    String gmailSyncResolutionsCsvPath
) {}
