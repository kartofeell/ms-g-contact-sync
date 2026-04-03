# User Story 7 - merge duplicates

As a user, I would like merge duplicates into single contacts, removing duplication and preserving information
- Use CVS file produced by find duplicates operation as an input
- For each of the duplicate contact groups, try tu merge them into one contact using following rules for each of the contact attributes
  - if attribute has the same value for all duplicate contacts in a group, use it for the final value
  - for `EmailAddresses` attribute, build a superset of all unique email addresses from all contacts in the group.
  - if any other attribute has a different value across duplicate contacts in a group, ask user which value to choose, and respect the choice. To help the user decide, the application should display context for each option (e.g., the display name, emails, and phone numbers of the contact(s) associated with that value).
  - at this stage user may choose not to merge contacts. In such case remove group from the list of duplicates
  - always preserve `CreatedDateTime` and `LastModifiedDateTime` from the contact that is going to be updated (the first one in the group), without asking the user for input.
- As a result produce a new CSV file which is going to include following information
  - Operation that needs to be performed in contact source (GMail or Hotmail) to reflect merging decisions - either `Update` or `Delete` a contact
  - The CSV should include all properties of contact, `source`
- Ensure that any changes necessary are reflected in the command line options, configuration properties example, and in README
