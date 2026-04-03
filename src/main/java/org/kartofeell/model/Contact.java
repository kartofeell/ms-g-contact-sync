package org.kartofeell.model;

import java.util.List;

public record Contact(
    String id,
    String displayName,
    String givenName,
    String surname,
    List<String> emailAddresses,
    List<String> phoneNumbers
) {}
