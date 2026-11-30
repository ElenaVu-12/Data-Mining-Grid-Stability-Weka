package grid.model;

import weka.classifiers.trees.RandomForest;

public final class RandomForestModel {
    private RandomForestModel() {}

    public static RandomForest create(int seed) {
        RandomForest forest = new RandomForest();
        forest.setSeed(seed);
        forest.setNumIterations(100);
        return forest;
    }
}
