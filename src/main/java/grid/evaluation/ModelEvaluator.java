package grid.evaluation;

import grid.model.RandomForestModel;
import java.util.Locale;
import java.util.Random;
import weka.classifiers.AbstractClassifier;
import weka.classifiers.Classifier;
import weka.classifiers.Evaluation;
import weka.classifiers.trees.RandomForest;
import grid.model.LogisticModel;
import weka.core.Attribute;
import weka.core.Instance;
import weka.core.Instances;

import grid.data.DataLoader;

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

    private static final class TunedRandomForest extends AbstractClassifier {
    private static final long serialVersionUID = 1L;
    private static final int INNER_FOLDS = 3;
    private static final int[] MAX_DEPTHS = {0, 8, 16, 24};

    private final int seed;
    private RandomForest fittedModel;

    private TunedRandomForest(int seed) {
        this.seed = seed;
    }

    @Override
    public void buildClassifier(Instances outerTrain) throws Exception {
        int unstable = outerTrain.classAttribute().indexOfValue("unstable");
        int bestDepth = 0;
        double bestAuc = Double.NEGATIVE_INFINITY;

        for (int depth : MAX_DEPTHS) {
            RandomForest candidate = RandomForestModel.create(seed);
            candidate.setMaxDepth(depth);

            Evaluation innerResult = new Evaluation(outerTrain);
            innerResult.crossValidateModel(
                    candidate, outerTrain, INNER_FOLDS, new Random(seed));

            double auc = innerResult.areaUnderROC(unstable);
            if (Double.isFinite(auc) && auc > bestAuc) {
                bestAuc = auc;
                bestDepth = depth;
            }
        }

        if (!Double.isFinite(bestAuc)) {
            throw new IllegalStateException("Inner CV could not calculate ROC-AUC.");
        }

        fittedModel = RandomForestModel.create(seed);
        fittedModel.setMaxDepth(bestDepth);
        fittedModel.buildClassifier(outerTrain);

        System.out.printf(Locale.ROOT,
                "Selected maxDepth=%d | Inner ROC-AUC=%.4f%n",
                bestDepth, bestAuc);
    }

    @Override
    public double[] distributionForInstance(Instance instance) throws Exception {
        return fittedModel.distributionForInstance(instance);
    }
}

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || args.length > 2) {
            throw new IllegalArgumentException("Usage: ModelEvaluator <cleaned.arff> [seed]");
        }
        int seed = args.length == 2 ? Integer.parseInt(args[1]) : 42;
        Instances data = new DataLoader().load(args[0]);
        evaluate(new LogisticModel(), data, seed);
        evaluate(RandomForestModel.create(seed), data, seed);
        evaluate(new TunedRandomForest(seed), data, seed);
    }
}
