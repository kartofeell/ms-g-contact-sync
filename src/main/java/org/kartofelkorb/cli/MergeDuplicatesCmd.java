package org.kartofelkorb.cli;

import org.kartofelkorb.model.ContactResolution;
import org.kartofelkorb.model.DuplicateMatch;
import org.kartofelkorb.service.impl.InteractiveDuplicateMerger;
import picocli.CommandLine.Command;

import java.util.List;

@Command(name = "merge", description = "Interactively merge found duplicates")
public class MergeDuplicatesCmd extends BaseCommand {

    @Override
    public Integer call() throws Exception {
        System.out.println("Starting Interactive Duplicate Merge...");

        List<DuplicateMatch> matches = loadRequiredDuplicateMatches(getConfig().duplicatesCsvPath(), "Duplicates", "find-duplicates");
        if (matches == null) return 1;

        if (matches.isEmpty()) {
            System.out.println("No duplicates found to merge.");
            return 0;
        }

        InteractiveDuplicateMerger merger = getFactory().createMerger();
        List<ContactResolution> resolutions = merger.mergeDuplicates(matches);

        if (resolutions.isEmpty()) {
            System.out.println("No merges were performed.");
            return 0;
        }

        storeResolutions(resolutions, getConfig().mergedResolutionsCsvPath(), "resolution operations");
        System.out.println("Interactive Duplicate Merge Done!");

        return 0;
    }
}
