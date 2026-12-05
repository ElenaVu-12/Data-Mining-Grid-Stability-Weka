
package grid.p1;

import grid.data.DataLoader;
import weka.core.Instances;
import weka.core.converters.ArffSaver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public class TrainTestSplitter {

    public static void main(String[] args) throws Exception {

        String inputPath = args.length > 0
                ? args[0]
                : "data/processed/grid_clean.arff";

        // Load the cleaned dataset
        Instances data = new DataLoader().load(inputPath);

        // Reproducible stratified 80/20 split
        data.randomize(new Random(42));
        data.stratify(5);

        Instances train = data.trainCV(5, 0);
        Instances test = data.testCV(5, 0);

        // Export both datasets
        saveArff(train, "data/processed/grid_train.arff");
        saveArff(test, "data/processed/grid_test.arff");

        System.out.println("=== TRAIN / TEST SPLIT ===");
        System.out.println("Original: " + data.numInstances());
        System.out.println("Training: " + train.numInstances());
        System.out.println("Testing: " + test.numInstances());

        printDistribution("Training", train);
        printDistribution("Testing", test);

        System.out.println("Split completed successfully.");
    }

    private static void saveArff(
            Instances data, String filePath) throws Exception {

        Path path = Path.of(filePath);
        Files.createDirectories(path.getParent());

        ArffSaver saver = new ArffSaver();
        saver.setInstances(data);
        saver.setFile(path.toFile());
        saver.writeBatch();
    }

    private static void printDistribution(
            String name, Instances data) {

        int stable = 0;
        int unstable = 0;

        for (int i = 0; i < data.numInstances(); i++) {
            String label = data.instance(i).stringValue(
                    data.classIndex());

            if (label.equals("stable")) {
                stable++;
            } else if (label.equals("unstable")) {
                unstable++;
            }
        }

        System.out.println(
                name + " classes: stable=" + stable
                + ", unstable=" + unstable);
    }
}
