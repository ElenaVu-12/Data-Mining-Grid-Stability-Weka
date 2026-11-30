
package grid.p1;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class FeatureGroupValidator {

    public static void main(String[] args) throws Exception {

        Path configPath = Path.of("config/feature_groups.properties");
        Path dataPath = Path.of("data/processed/grid_clean.csv");

        // Step 1: Load configuration
        Properties config = new Properties();

        try (var reader = Files.newBufferedReader(configPath)) {
            config.load(reader);
        }

        // Step 2: Read processed dataset schema
        String header = Files.readAllLines(dataPath).get(0);
        List<String> columns = Arrays.asList(header.split(","));

        if (columns.size() != 12
                || !columns.get(11).equals("stabf")
                || new HashSet<>(columns).size() != 12) {
            throw new IllegalStateException("Invalid processed dataset schema");
        }

        Set<String> datasetFeatures =
                new LinkedHashSet<>(columns.subList(0, 11));

        if (datasetFeatures.contains("p1")
                || datasetFeatures.contains("stab")) {
            throw new IllegalStateException("Excluded attributes detected");
        }

        // Step 3: Validate feature groups
        String[] groupNames = {
            "reaction_time", "power", "price_elasticity"
        };

        Map<String, List<String>> groups = new LinkedHashMap<>();
        Set<String> allFeatures = new LinkedHashSet<>();

        System.out.println("--- Feature Group Validation ---");

        for (String group : groupNames) {

            String value = config.getProperty("group." + group);

            if (value == null || value.isBlank()) {
                throw new IllegalStateException("Missing group: " + group);
            }

            List<String> features = Arrays.stream(value.split(",", -1))
                    .map(String::trim)
                    .toList();

            for (String feature : features) {

                if (!datasetFeatures.contains(feature)) {
                    throw new IllegalStateException(
                        "Unknown feature: " + feature
                    );
                }

                if (!allFeatures.add(feature)) {
                    throw new IllegalStateException(
                        "Duplicate feature: " + feature
                    );
                }
            }

            groups.put(group, features);

            System.out.println(
                group + ": " + features.size() + " features"
            );
        }

        if (!allFeatures.equals(datasetFeatures)) {
            throw new IllegalStateException(
                "Feature groups do not cover all 11 predictors"
            );
        }

        System.out.println("Total unique features: " + allFeatures.size());

        // Step 4: Validate experiment subsets
        String[][] expectedSubsets = {
            {"reaction_time", "power", "price_elasticity"}, // E0
            {"power", "price_elasticity"},                  // E1
            {"reaction_time", "price_elasticity"},          // E2
            {"reaction_time", "power"},                     // E3
            {"reaction_time"},                              // E4
            {"power"},                                      // E5
            {"price_elasticity"}                            // E6
        };

        System.out.println("\n--- Ablation Subset Validation ---");

        for (int i = 0; i < expectedSubsets.length; i++) {

            String experiment = "E" + i;
            String value = config.getProperty("subset." + experiment);

            if (value == null || value.isBlank()) {
                throw new IllegalStateException(
                    "Missing subset: " + experiment
                );
            }

            List<String> selectedGroups = Arrays.stream(value.split(",", -1))
                    .map(String::trim)
                    .toList();

            Set<String> uniqueGroups = new LinkedHashSet<>(selectedGroups);

            if (uniqueGroups.size() != selectedGroups.size()
                    || !uniqueGroups.equals(
                        new HashSet<>(Arrays.asList(expectedSubsets[i]))
                    )) {
                throw new IllegalStateException(
                    "Invalid group combination: " + experiment
                );
            }

            int featureCount = 0;

            for (String group : selectedGroups) {
                featureCount += groups.get(group).size();
            }

            System.out.println(
                experiment + ": " + featureCount + " features - PASS"
            );
        }

        System.out.println("\nW2.1 VALIDATION PASSED");
    }
}
