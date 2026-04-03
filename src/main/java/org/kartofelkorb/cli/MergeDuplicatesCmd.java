package org.kartofelkorb.cli;

import org.kartofelkorb.Main;
import org.kartofelkorb.model.AppConfig;
import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.service.DuplicateMatchReader;
import org.kartofelkorb.service.ResolutionStorage;
import org.kartofelkorb.service.ServiceFactory;
import org.kartofelkorb.service.impl.InteractiveDuplicateMerger;
import picocli.CommandLine.Command;
import picocli.CommandLine.ParentCommand;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "merge", description = "Interactively merge found duplicates")
public class MergeDuplicatesCmd implements Callable<Integer> {

    @ParentCommand
    private Main main;

    @Override
    public Integer call() throws Exception {
        ServiceFactory factory = main.getServiceFactory();
        AppConfig config = factory.getConfig();

        System.out.println("Starting Interactive Duplicate Merge...");
        Path duplicatesPath = Paths.get(config.duplicatesCsvPath());
        if (!Files.exists(duplicatesPath)) {
            System.out.println("Duplicates file not found: " + config.duplicatesCsvPath());
            System.out.println("Please run 'find-duplicates' first.");
            return 1;
        }

        System.out.println("Reading duplicates from " + duplicatesPath.toAbsolutePath() + "...");
        DuplicateMatchReader reader = factory.createDuplicateMatchReader(config.duplicatesCsvPath());
        List<DuplicateMatch> matches = reader.readAll();

        if (matches.isEmpty()) {
            System.out.println("No duplicates found to merge.");
            return 0;
        }

        InteractiveDuplicateMerger merger = factory.createMerger();
        List<ContactResolution> resolutions = merger.mergeDuplicates(matches);

        if (resolutions.isEmpty()) {
            System.out.println("No merges were performed.");
            return 0;
        }

        Path resolutionsPath = Paths.get(config.mergedResolutionsCsvPath());
        System.out.println("Exporting " + resolutions.size() + " resolution operations to " + resolutionsPath.toAbsolutePath() + "...");
        ResolutionStorage storage = factory.createResolutionStorage(config.mergedResolutionsCsvPath());
        storage.store(resolutions);
        System.out.println("Interactive Duplicate Merge Done!");

        return 0;
    }
}
