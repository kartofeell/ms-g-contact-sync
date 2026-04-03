# User Story 6 - Find duplicates

As a user, I would like to have an ability to find duplicates in the contactenated contact list, stored in CSV
- Use contactenated contacts CSV as the source of truth
- Compare all contacts within each source (GMail or Hotmail) with each other in order to find similar ones.
- Duplicates should NOT be detected across different sources (e.g., a Hotmail contact should not be matched with a GMail contact).
- Contact is similar when either name matches, last six digits of phone number matches, or email addresses are the same
- Make comparison case-insensitive, and ignore white spaces
- The result of the operation should be a new CSV file, which contains all contact attributes (from the source CSV), prefixed with a GroupId and a list of MatchReasons.
- GroupId is a unique identifier for the cluster of duplicates.
- MatchReasons is a comma-separated list of reasons why the contact was included in the group (NAME, PHONE, EMAIL).
- Ensure that any changes necessary are reflected in the command line options, configuration properties example, and in README
