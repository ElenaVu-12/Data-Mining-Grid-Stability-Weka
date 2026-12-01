package grid.pipeline;

import grid.data.DataLoader;
import grid.model.LogisticModel;
import grid.model.ModelSerializer;
import grid.model.RandomForestModel;
import weka.classifiers.Classifier;
import weka.core.Instances;

public class TrainingPipeline {

    public static final int DEFAULT_SEED = 42;

    private final DataLoader dataLoader;
    private final ModelSerializer modelSerializer;

    public TrainingPipeline() {
        this.dataLoader = new DataLoader();
        this.modelSerializer = new ModelSerializer();
    }

    // Trains a single classifier on the dataset, logs training runtime, and saves the .model file
    public Classifier trainAndSave(String modelName, Classifier model, Instances trainData, String outputPath) throws Exception {
        System.out.println("[Pipeline] Training " + modelName + " on " + trainData.numInstances() + " instances...");
        long startTime = System.nanoTime();

        model.buildClassifier(trainData);

        long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;
        System.out.println("[Pipeline] " + modelName + " trained in " + elapsedMs + " ms.");

        modelSerializer.save(model, outputPath);
        System.out.println("[Pipeline] Saved model to: " + outputPath);

        return model;
    }

    // Loads the dataset once and trains + serializes both Logistic Regression and Random Forest
    public void runAll(String datasetPath) throws Exception {
        Instances data = (datasetPath == null || datasetPath.isBlank())
                ? dataLoader.loadDefault()
                : dataLoader.load(datasetPath);

        // 1. Train & save Logistic Regression
        Classifier logistic = new LogisticModel();
        trainAndSave("Logistic Regression", logistic, data, ModelSerializer.LOGISTIC_MODEL_PATH);

        // 2. Train & save Random Forest using Minh Anh's factory method and team seed 42
        Classifier randomForest = RandomForestModel.create(DEFAULT_SEED);
        trainAndSave("Random Forest", randomForest, data, ModelSerializer.RANDOM_FOREST_MODEL_PATH);
    }
}