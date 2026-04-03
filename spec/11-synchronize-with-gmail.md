# User Story 11 - Synchronize with GMail

As a user, given the list of replication operations, I want to have the applied in my GMail account.
- Before proceeding with the operation, ask user to confirm, as this is a potentially destructive operation
- Create a backup of the current set of contacts on my GMail account. Use existing functionality for fetching GMail contacts to do that
- Use result CSV file of replication operation, and the backup mentioned in previous point as inputs
- Go through all operations in replication operations file, and apply them to the contact on the GMail server using API
- Before executing Update or Delete operation, verify that the backup and replication operation for given contact have the same last modified date time - use this attribute as an optimistic lock
- If the Last Modified Date Time is different in backup vs local copy, it means a conflict, use interactive duplicate merger to resolve it
- Apply results of the conflict resolution directly on the server, and save it as an entry in a new CSV file.
- Ensure that any changes necessary are reflected in the command line options, configuration properties example, and in README