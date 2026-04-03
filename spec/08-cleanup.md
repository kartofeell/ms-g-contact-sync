# User Story 8 - Cleanup

As a user, I would like make sure the information stored in attributes of contacts is clean and well formatted.
- Go through all contacts, all attributes, and remove leading and trailing whitespaces from all of them
- Replace all non-breakable-space characters with regular space characters.
- Use list of concatenated contacts and list of merged duplicated resolutions as an input.
- For merged duplicate resolutions, analyze only contacts with `Update` operation
- Produce output as a new CSV file will contain all contacts modified as a result of the cleanup, as well as all results of duplicate resolutions, cleaned up as well.
- The output should have Operation column which will indicate whether and how contact needs to be in external system - `Update`, `Delete`. 
- `Delete` operations which are result of the duplicate resolution to the output should be part of the output
- Ensure that any changes necessary are reflected in the command line options, configuration properties example, and in README