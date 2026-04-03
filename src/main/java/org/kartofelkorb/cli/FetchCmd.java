package org.kartofelkorb.cli;

import picocli.CommandLine.Command;

@Command(name = "fetch", 
         description = "Fetch contacts from external sources",
         subcommands = {FetchMicrosoftCmd.class, FetchGoogleCmd.class})
public class FetchCmd {
}
