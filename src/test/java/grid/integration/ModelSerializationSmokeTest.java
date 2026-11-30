
package grid.integration;

import grid.data.DataLoader;
import grid.model.LogisticModel;
import grid.model.ModelSerializer;
import grid.model.RandomForestModel;

import java.nio.file.Files;
import java.nio.file.Path;

import weka.classifiers.Classifier;
import weka.core.Instance;
import weka.core.Instances;

public class ModelSerializationSmokeTest {

    public static void main(String[] args) throws Exception {

        Instances data = new DataLoader().load(
            "data/processed/grid_clean.arff"
        );

        ModelSerializer serializer = new ModelSerializer();

        Path outputDir = Path.of("target/serialization-smoke");
        Files.createDirectories(outputDir);

        testModel(
            "LogisticModel",
            new LogisticModel(),
            data,
            serializer,
            outputDir.resolve("LOGISTIC_REGRESSION.model")
        );

        testModel(
            "RandomForest",
            RandomForestModel.create(42),
            data,
            serializer,
            outputDir.resolve("RANDOM_FOREST.model")
        );

        System.out.println(
            "\nAll serialization tests PASSED."
        );
    }

    private static void testModel(
            String name,
            Classifier model,
            Instances data,
            ModelSerializer serializer,
            Path modelPath
    ) throws Exception {

        System.out.println("\nTesting: " + name);

        // Train original model
        model.buildClassifier(data);

        // Save model to disk
        serializer.save(model, modelPath.toString());

        // Load model from disk
        Classifier loaded = serializer.load(modelPath.toString());

        // Verify saved file exists and is not empty
        if (!Files.isRegularFile(modelPath)
                || Files.size(modelPath) == 0) {
            throw new IllegalStateException(
                "Model file is missing or empty"
            );
        }

        // Compare probability predictions on 20 instances
        int testCount = Math.min(20, data.numInstances());

        for (int i = 0; i < testCount; i++) {

            Instance instance = (Instance) data.instance(i).copy();
            instance.setDataset(data);

            // Do not expose the actual label during prediction
            instance.setClassMissing();

            double[] before = model.distributionForInstance(instance);
            double[] after = loaded.distributionForInstance(instance);

            if (before.length != after.length) {
                throw new IllegalStateException(
                    "Prediction length mismatch at instance " + i
                );
            }

            for (int j = 0; j < before.length; j++) {

                if (!Double.isFinite(before[j])
                        || !Double.isFinite(after[j])
                        || Math.abs(before[j] - after[j]) > 1e-12) {

                    throw new IllegalStateException(
                        "Prediction mismatch at instance "
                        + i + ", class " + j
                    );
                }
            }
        }

        System.out.println("Saved file: " + modelPath);
        System.out.println("Predictions checked: " + testCount);
        System.out.println("Serialization: PASSED");
    }
}
