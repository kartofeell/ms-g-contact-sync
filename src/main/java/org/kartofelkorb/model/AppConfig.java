package org.kartofelkorb.model;

public record AppConfig(
    String azureClientId,
    String azureTenantId,
    String storageCsvPath
) {}
