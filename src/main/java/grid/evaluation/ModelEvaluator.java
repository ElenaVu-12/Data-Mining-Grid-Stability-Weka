package grid.evaluation;

import grid.model.RandomForestModel;
import java.util.Locale;
import java.util.Random;
import weka.classifiers.AbstractClassifier;
import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.functions.Logistic;
import weka.core.Attribute;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.converters.ConverterUtils.DataSource;

public final class ModelEvaluator {
    private static final int FOLDS = 10;

    private ModelEvaluator() {}

    public static Evaluation evaluate(Classifier prototype, Instances input, int seed)
            throws Exception {
        Instances data = new Instances(input);
        Attribute target = data.attribute("stabf");
        if (target == null || !target.isNominal() || target.numValues() != 2
                || target.indexOfValue("stable") < 0 || target.indexOfValue("unstable") < 0
                || data.attribute("stab") != null) {
            throw new IllegalArgumentException(
                    "Use cleaned data with nominal stabf {stable,unstable} and without stab.");
        }
        data.setClass(target);
        int[] counts = data.attributeStats(data.classIndex()).nominalCounts;
        if (data.attributeStats(data.classIndex()).missingCount != 0
                || counts[0] < FOLDS || counts[1] < FOLDS) {
            throw new IllegalArgumentException(
                    "Expected a label on every row and at least ten rows per class.");
        }

        data.randomize(new Random(seed));
        data.stratify(FOLDS);
        Evaluation result = new Evaluation(data);
        long trainNanos = 0;
        long predictNanos = 0;
        for (int fold = 0; fold < FOLDS; fold++) {
            Instances train = data.trainCV(FOLDS, fold);
            Instances test = data.testCV(FOLDS, fold);
            Classifier model = AbstractClassifier.makeCopy(prototype);
            result.setPriors(train);

            long start = System.nanoTime();
            model.buildClassifier(train);
            trainNanos += System.nanoTime() - start;

            for (int i = 0; i < test.numInstances(); i++) {
                Instance row = test.instance(i);
                Instance unlabeled = (Instance) row.copy();
                unlabeled.setDataset(test);
                unlabeled.setClassMissing();
                start = System.nanoTime();
                double[] probabilities = model.distributionForInstance(unlabeled);
                predictNanos += System.nanoTime() - start;
                result.evaluateModelOnceAndRecordPrediction(probabilities, row);
            }
        }

        int unstable = target.indexOfValue("unstable");
        System.out.printf(Locale.ROOT,
                "%n%s | Accuracy %.2f%% | Precision %.4f | Recall %.4f | F1 %.4f | ROC-AUC %.4f%n",
                prototype.getClass().getSimpleName(), result.pctCorrect(),
                result.precision(unstable), result.recall(unstable),
                result.fMeasure(unstable), result.areaUnderROC(unstable));
        System.out.printf(Locale.ROOT,
                "Total across folds: train %.3f ms | predict %.3f ms%n",
                trainNanos / 1e6, predictNanos / 1e6);
        System.out.println(result.toMatrixString());
        return result;
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || args.length > 2) {
            throw new IllegalArgumentException("Usage: ModelEvaluator <cleaned.arff> [seed]");
        }
        int seed = args.length == 2 ? Integer.parseInt(args[1]) : 42;
        Instances data = DataSource.read(args[0]);
        evaluate(new Logistic(), data, seed);
        evaluate(RandomForestModel.create(seed), data, seed);
    }
}
