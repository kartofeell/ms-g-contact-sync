package org.kartofelkorb.cli;

import picocli.CommandLine.Command;

@Command(name = "sync", 
         description = "Synchronize changes to external servers",
         subcommands = {SyncMicrosoftCmd.class, SyncGoogleCmd.class})
public class SyncCmd {
}
