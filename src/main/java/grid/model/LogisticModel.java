package grid.model;

import weka.classifiers.AbstractClassifier;
import weka.classifiers.functions.Logistic;
import weka.core.Instance;
import weka.core.Instances;

public class LogisticModel extends AbstractClassifier {

    private static final long serialVersionUID = 1L;

    // Underlying Weka Multinomial/Binary Logistic Regression classifier
    private final Logistic classifier;

    // Default constructor using Weka's standard ridge regularization (1e-8)
    public LogisticModel() {
        this(1.0E-8, -1);
    }

    // Overloaded constructor allowing custom ridge penalty and max iterations (-1 = until convergence)
    public LogisticModel(double ridge, int maxIts) {
        this.classifier = new Logistic();
        this.classifier.setRidge(ridge);
        this.classifier.setMaxIts(maxIts);
    }

    // Trains the Logistic Regression weights on the provided training dataset
    @Override
    public void buildClassifier(Instances trainingData) throws Exception {
        classifier.buildClassifier(trainingData);
    }

    // Predicts the class index (0.0 or 1.0) for a single grid instance
    @Override
    public double classifyInstance(Instance instance) throws Exception {
        return classifier.classifyInstance(instance);
    }

    // Returns class probability distribution [P(stable), P(unstable)] needed for ROC-AUC
    @Override
    public double[] distributionForInstance(Instance instance) throws Exception {
        return classifier.distributionForInstance(instance);
    }

    // Exposes the underlying Weka Logistic instance if coefficients or options need inspection
    public Logistic getUnderlyingClassifier() {
        return classifier;
    }

    // Prints learned feature weights and odds ratios when printed to console/logs
    @Override
    public String toString() {
        return classifier.toString();
    }
}