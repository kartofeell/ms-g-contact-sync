# User Story 9 - Replication

As a user, I would like all my contacts, including all the changes I made to them replicated to both Sources. 
- Use following inputs for the replication operation
  - Cleaned up contacts prepared by the cleanup operation
  - CSV file that contains all contacts from both sources
- Match each of the contacts that is not marked for deletion with the respective contact from the other Source, by Email, Name and Phone Numbers, using similar rules as in Duplicate Finder.
- If a contact exists both in cleaned up contacts CSV, and in concatenated contacts CSV, then use the cleaned up version
- If a contact exists in one source, but does not exist in other, then add a new `Create` operation to the output for this contact
- If a matching contact exists in one source, but it is marked for deletion in the second source, mark it for the deletion in the first source, and vice versa
- If a matching contact exists in both sources, but some of the attributes are different, apply the same merging logic as in Duplicate Merger. Allow user to resolve conflicts interactive. 
- Use list of concatenated contacts and list of merged duplicated resolutions as an input.
- For merged duplicate resolutions, analyze only contacts with `Update` operation
- Produce output as a new CSV file will contain list of operation to perform in each of the external systems - `Update`, `Delete`, `Create`, along with contact data for given operation.
- Ensure that any changes necessary are reflected in the command line options, configuration properties example, and in README
