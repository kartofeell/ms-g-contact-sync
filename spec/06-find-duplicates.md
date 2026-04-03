# User Story 6 - Find duplicates

As a user, I would like to have an ability to find duplicates in the contactenated contact list, stored in CSV
- Use contactenated contacts CSV as the source of truth
- Compare all contacts with each other in order to find similar ones
- Contact is similar when either name matches, last six digits of phone number matches, or email addresses are the same
- Make comparison case-insensitive, and ignore white spaces
- The result of the operation should be a new CSV file, which contains each pair of unique identifiers of contacts (Source and ID), and results of matching
- Ensure that any changes necessary are reflected in the command line options, configuration properties example, and in README
