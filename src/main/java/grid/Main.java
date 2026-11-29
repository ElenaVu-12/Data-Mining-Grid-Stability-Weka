package grid;

import java.util.Locale;

import grid.data.DataLoader;
import grid.evaluation.ModelEvaluator;
import grid.model.LogisticModel;
import grid.model.ModelSerializer;
import grid.model.RandomForestModel;
import grid.pipeline.TrainingPipeline;
import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.core.Attribute;
import weka.core.Instance;
import weka.core.Instances;

public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        String command = args[0].toLowerCase(Locale.ROOT);

        try {
            switch (command) {
                case "train" -> handleTrain(args);
                case "test" -> handleTest(args);
                case "cv" -> handleCrossValidation(args);
                case "predict" -> handlePredict(args);
                default -> {
                    System.err.println("Unknown command: " + args[0]);
                    printUsage();
                    System.exit(1);
                }
            }
        } catch (Exception e) {
            System.err.println("[Error] " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    // Command 1: train [datasetPath]
    // Trains both Logistic Regression and Random Forest and saves .model files
    private static void handleTrain(String[] args) throws Exception {
        String datasetPath = (args.length >= 2) ? args[1] : DataLoader.DEFAULT_ARFF_PATH;
        TrainingPipeline pipeline = new TrainingPipeline();
        pipeline.runAll(datasetPath);
        System.out.println("[Main] Training completed successfully.");
    }

    // Command 2: test <modelPath> [datasetPath]
    // Loads a serialized .model file and evaluates it on the given dataset
    private static void handleTest(String[] args) throws Exception {
        if (args.length < 2) {
            throw new IllegalArgumentException("Usage: test <modelPath> [datasetPath]");
        }

        String modelPath = args[1];
        String datasetPath = (args.length >= 3) ? args[2] : DataLoader.DEFAULT_ARFF_PATH;

        DataLoader loader = new DataLoader();
        ModelSerializer serializer = new ModelSerializer();

        Instances testData = loader.load(datasetPath);
        Classifier model = serializer.load(modelPath);

        long startTime = System.nanoTime();
        Evaluation eval = new Evaluation(testData);
        eval.evaluateModel(model, testData);
        long predictMs = (System.nanoTime() - startTime) / 1_000_000;

        Attribute target = testData.classAttribute();
        int unstableIdx = target.indexOfValue("unstable");
        if (unstableIdx < 0) {
            unstableIdx = 1; // fallback if class order differs
        }

        System.out.printf(Locale.ROOT,
                "%n[Test] Model: %s | Dataset: %s (%d rows)%n",
                modelPath, datasetPath, testData.numInstances());
        System.out.printf(Locale.ROOT,
                "Accuracy: %.2f%% | Precision: %.4f | Recall: %.4f | F1: %.4f | ROC-AUC: %.4f | Predict Time: %d ms%n",
                eval.pctCorrect(),
                eval.precision(unstableIdx),
                eval.recall(unstableIdx),
                eval.fMeasure(unstableIdx),
                eval.areaUnderROC(unstableIdx),
                predictMs);
        System.out.println(eval.toMatrixString());
    }

    // Command 3: cv [datasetPath] [seed]
    // Runs P3's Stratified 10-Fold Cross-Validation on both models
    private static void handleCrossValidation(String[] args) throws Exception {
        String datasetPath = (args.length >= 2) ? args[1] : DataLoader.DEFAULT_ARFF_PATH;
        int seed = (args.length >= 3) ? Integer.parseInt(args[2]) : TrainingPipeline.DEFAULT_SEED;

        DataLoader loader = new DataLoader();
        Instances data = loader.load(datasetPath);

        ModelEvaluator.evaluate(new LogisticModel(), data, seed);
        ModelEvaluator.evaluate(RandomForestModel.create(seed), data, seed);
    }

    // Command 4: predict <modelPath> <inputDatasetPath> [maxRows]
    // Loads a saved .model file and outputs per-instance predicted labels and probabilities
    private static void handlePredict(String[] args) throws Exception {
        if (args.length < 3) {
            throw new IllegalArgumentException("Usage: predict <modelPath> <inputDatasetPath> [maxRows]");
        }

        String modelPath = args[1];
        String inputPath = args[2];
        int maxRows = (args.length >= 4) ? Integer.parseInt(args[3]) : 10;

        DataLoader loader = new DataLoader();
        ModelSerializer serializer = new ModelSerializer();

        Instances data = loader.load(inputPath);
        Classifier model = serializer.load(modelPath);
        Attribute target = data.classAttribute();

        int limit = Math.min(maxRows, data.numInstances());
        System.out.printf(Locale.ROOT,
                "%n[Predict] Showing first %d of %d instances using %s:%n",
                limit, data.numInstances(), modelPath);

        long startTime = System.nanoTime();
        for (int i = 0; i < limit; i++) {
            Instance instance = data.instance(i);
            double predIndex = model.classifyInstance(instance);
            double[] probs = model.distributionForInstance(instance);
            String predictedLabel = target.value((int) predIndex);

            System.out.printf(Locale.ROOT,
                    "Row %3d -> Predicted: %-8s | Probabilities [stable=%.4f, unstable=%.4f]%n",
                    i + 1,
                    predictedLabel,
                    probs[target.indexOfValue("stable")],
                    probs[target.indexOfValue("unstable")]);
        }
        long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;
        System.out.println("[Predict] Completed in " + elapsedMs + " ms.");
    }

    private static void printUsage() {
        System.out.println("""
                Usage: mvn exec:java -Dexec.args="<command> [options]"
                Commands:
                  train   [datasetPath]                         Train Logistic Regression & Random Forest and save .model files
                  test    <modelPath> [datasetPath]             Evaluate a saved .model file on a dataset
                  cv      [datasetPath] [seed]                  Run stratified 10-fold cross-validation on both models
                  predict <modelPath> <datasetPath> [maxRows]   Predict stability labels & probabilities for instances
                """);
    }
}