package grid.model;

import weka.classifiers.Classifier;
import weka.core.SerializationHelper;

import java.io.File;
import java.io.FileNotFoundException;

public class ModelSerializer {

    // Default directory and standard filenames defined in the project structure
    public static final String DEFAULT_MODEL_DIR = "outputs/models";
    public static final String LOGISTIC_MODEL_PATH = DEFAULT_MODEL_DIR + "/LOGISTIC_REGRESSION.model";
    public static final String RANDOM_FOREST_MODEL_PATH = DEFAULT_MODEL_DIR + "/RANDOM_FOREST.model";

    // Serializes any trained Weka Classifier to disk, creating parent directories if needed
    public void save(Classifier model, String filePath) throws Exception {
        if (model == null) {
            throw new IllegalArgumentException("Cannot save a null model.");
        }

        File outputFile = new File(filePath);
        File parentDir = outputFile.getParentFile();
        // Automatically create outputs/models/ if it does not exist yet
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        SerializationHelper.write(outputFile.getAbsolutePath(), model);
    }

    // Deserializes a saved .model file back into a Weka Classifier object
    public Classifier load(String filePath) throws Exception {
        File modelFile = new File(filePath);
        if (!modelFile.exists() || !modelFile.isFile()) {
            throw new FileNotFoundException("Model file not found: " + modelFile.getAbsolutePath());
        }

        Object loaded = SerializationHelper.read(modelFile.getAbsolutePath());
        if (!(loaded instanceof Classifier)) {
            throw new IllegalStateException("Deserialized object is not a Weka Classifier: " + filePath);
        }

        return (Classifier) loaded;
    }
}