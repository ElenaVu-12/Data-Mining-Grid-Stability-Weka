
package grid.p1;

import grid.data.DataLoader;
import grid.model.RandomForestModel;

import weka.classifiers.Evaluation;
import weka.core.Instances;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.Remove;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import grid.evaluation.ModelEvaluator;

public class FeatureAblation {

    private static final int SEED = 42;
    private static final int FOLDS = 10;

    public static void main(String[] args) throws Exception {

        // 1. Load feature group configuration
        Properties config = new Properties();

        try (var reader = Files.newBufferedReader(
                Path.of("config/feature_groups.properties"))) {
            config.load(reader);
        }

        // 2. Load processed dataset
        Instances fullData = new DataLoader()
                .load("data/processed/grid_clean.arff");

        fullData.setClassIndex(fullData.numAttributes() - 1);

        int positiveClass = fullData.classAttribute()
                .indexOfValue("unstable");

        if (positiveClass < 0) {
            throw new IllegalStateException(
                    "Class 'unstable' not found");
        }

        // 3. Prepare CSV output
        StringBuilder csv = new StringBuilder();

        csv.append(
            "experiment,included_groups,num_features," +
            "accuracy,precision,recall,f1,roc_auc," +
            "accuracy_change_pp\n"
        );

        double baselineAccuracy = 0;

        System.out.println("=== W2.2 FEATURE ABLATION ===");
        System.out.println("Model: Random Forest");
        System.out.println("CV: 10 folds | Seed: 42");
        System.out.println("Positive class: unstable\n");

        // 4. Run experiments E0-E6
        for (int i = 0; i <= 6; i++) {

            String experiment = "E" + i;

            String includedGroups = require(
                    config, "subset." + experiment);

            // Create feature subset
            Instances subset = createSubset(
                    fullData, config, includedGroups);

            // Evaluate using the team's RandomForestModel
            Evaluation evaluation = ModelEvaluator.evaluate(
                    RandomForestModel.create(SEED),
                    subset,
                    SEED
            );

            // Collect metrics for unstable class
            double accuracy = evaluation.pctCorrect();
            double precision = evaluation.precision(positiveClass);
            double recall = evaluation.recall(positiveClass);
            double f1 = evaluation.fMeasure(positiveClass);
            double auc = evaluation.areaUnderROC(positiveClass);

            if (i == 0) {
                baselineAccuracy = accuracy;
            }

            double accuracyChange = accuracy - baselineAccuracy;

            int featureCount = subset.numAttributes() - 1;

            System.out.printf(
                Locale.US,
                "%s | Features: %d | Accuracy: %.2f%% | " +
                "F1: %.4f | AUC: %.4f | Delta: %+.2f pp%n",
                experiment, featureCount,
                accuracy, f1, auc, accuracyChange
            );

            // Write one CSV row
            csv.append(String.format(
                Locale.US,
                "%s,%s,%d,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f%n",
                experiment,
                includedGroups.replace(",", "+"),
                featureCount,
                accuracy,
                precision,
                recall,
                f1,
                auc,
                accuracyChange
            ));
        }

        // 5. Save results
        Path outputPath = Path.of(
                "outputs/metrics/feature_ablation.csv");

        Files.createDirectories(outputPath.getParent());
        Files.writeString(outputPath, csv.toString());

        System.out.println("\nResults saved: " + outputPath);
        System.out.println("W2.2 EXPERIMENTS COMPLETED");
    }

    private static String require(
            Properties config, String key) {

        String value = config.getProperty(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing configuration: " + key);
        }

        return value.trim();
    }

    private static Instances createSubset(
            Instances fullData,
            Properties config,
            String includedGroups) throws Exception {

        // Collect features from selected groups
        Set<String> selectedFeatures = new LinkedHashSet<>();

        for (String group : includedGroups.split(",")) {

            String features = require(
                    config, "group." + group.trim());

            for (String feature : features.split(",")) {

                if (!selectedFeatures.add(feature.trim())) {
                    throw new IllegalArgumentException(
                            "Duplicate feature: " + feature);
                }
            }
        }

        if (selectedFeatures.contains(
                fullData.classAttribute().name())) {
            throw new IllegalArgumentException(
                    "Target cannot be a predictor");
        }

        // Keep features in their original dataset order
        List<String> indices = new ArrayList<>();

        for (int i = 0; i < fullData.numAttributes(); i++) {

            if (i == fullData.classIndex()
                    || selectedFeatures.remove(
                        fullData.attribute(i).name())) {

                // Weka Remove uses 1-based indices
                indices.add(String.valueOf(i + 1));
            }
        }

        if (!selectedFeatures.isEmpty()) {
            throw new IllegalArgumentException(
                    "Unknown features: " + selectedFeatures);
        }

        // Remove attributes outside the selected groups
        Remove remove = new Remove();

        remove.setAttributeIndices(String.join(",", indices));
        remove.setInvertSelection(true);
        remove.setInputFormat(fullData);

        Instances subset = Filter.useFilter(fullData, remove);

        subset.setClassIndex(subset.numAttributes() - 1);

        return subset;
    }
}
