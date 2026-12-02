package grid.data;

import weka.core.Attribute;
import weka.core.Instances;
import weka.core.converters.ArffLoader;
import weka.core.converters.CSVLoader;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

public class DataLoader {

    // Default cleaned dataset path produced by P1
    public static final String DEFAULT_ARFF_PATH = "data/processed/grid_clean.arff";
    // Target class label column name (nominal: stable / unstable)
    public static final String TARGET_ATTRIBUTE = "stabf";
    // Continuous stability column that must be excluded to prevent data leakage
    private static final String LEAKAGE_ATTRIBUTE = "stab";

    // Convenience method to load the team's default processed ARFF file
    public Instances loadDefault() throws IOException {
        return load(DEFAULT_ARFF_PATH);
    }

    // Loads either an .arff or .csv dataset into Weka Instances and configures the class index
    public Instances load(String filePath) throws IOException {
        File file = new File(filePath);
        // Verify the file exists on disk before passing it to Weka
        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("Dataset file not found: " + file.getAbsolutePath());
        }

        Instances data;
        String lowerPath = filePath.toLowerCase();

        // Select the appropriate Weka loader based on file extension
        if (lowerPath.endsWith(".arff")) {
            ArffLoader loader = new ArffLoader();
            loader.setFile(file);
            data = loader.getDataSet();
        } else if (lowerPath.endsWith(".csv")) {
            CSVLoader loader = new CSVLoader();
            loader.setFile(file);
            data = loader.getDataSet();
        } else {
            throw new IllegalArgumentException("Unsupported file format (expected .arff or .csv): " + filePath);
        }

        // Validate schema rules and set the target attribute index
        validateAndConfigure(data);
        return data;
    }

    private void validateAndConfigure(Instances data) {
        // Ensure the loaded dataset contains at least one row
        if (data == null || data.numInstances() == 0) {
            throw new IllegalStateException("Loaded dataset is empty.");
        }

        // Block training if the leaky 'stab' column is still present in the features
        if (data.attribute(LEAKAGE_ATTRIBUTE) != null) {
            throw new IllegalStateException(
                "Data leakage detected: attribute '" + LEAKAGE_ATTRIBUTE + "' must be removed before training."
            );
        }

        // Look up 'stabf' dynamically by name (safe even if columns like 'p1' are dropped or reordered)
        Attribute targetAttr = data.attribute(TARGET_ATTRIBUTE);
        if (targetAttr == null) {
            throw new IllegalStateException(
                "Target attribute '" + TARGET_ATTRIBUTE + "' not found in dataset."
            );
        }

        // Verify the target is nominal so Weka treats this as binary classification
        if (!targetAttr.isNominal()) {
            throw new IllegalStateException(
                "Target attribute '" + TARGET_ATTRIBUTE + "' must be nominal (expected {stable, unstable})."
            );
        }

        // Tell Weka which column is the output label (y); all other columns become predictors (X)
        data.setClassIndex(targetAttr.index());
    }
}
