package org.kartofelkorb;

import org.kartofelkorb.cli.*;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.service.ConfigLoader;
import org.kartofelkorb.service.ServiceFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;

import java.io.IOException;
import java.util.concurrent.Callable;

@Command(name = "contact-sync", mixinStandardHelpOptions = true, version = "1.0",
        description = "Fetches and synchronizes contacts between Hotmail and Gmail.",
        subcommands = {
                FetchCmd.class,
                ConcatenateCmd.class,
                FindDuplicatesCmd.class,
                MergeDuplicatesCmd.class,
                CleanupCmd.class,
                ReplicateCmd.class,
                SyncCmd.class,
                VCardExportCmd.class
        })
public class Main implements Callable<Integer> {
    private static final String CONFIG_FILE = "config.properties";
    private ServiceFactory serviceFactory;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Main()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() throws Exception {
        // This is called when no subcommand is specified
        new CommandLine(this).usage(System.out);
        return 0;
    }

    public ServiceFactory getServiceFactory() {
        if (serviceFactory == null) {
            ConfigLoader configLoader = new ConfigLoader(CONFIG_FILE);
            try {
                AppConfig config = configLoader.load();
                serviceFactory = new ServiceFactory(config);
            } catch (IOException e) {
                throw new RuntimeException("Failed to load configuration from " + CONFIG_FILE, e);
            }
        }
        return serviceFactory;
    }
}
