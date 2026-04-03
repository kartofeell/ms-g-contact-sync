package org.kartofelkorb.model;

public record PhysicalAddress(
    String street,
    String city,
    String state,
    String countryOrRegion,
    String postalCode
) {}
