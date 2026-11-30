# W2.3 – Feature Contribution Analysis

## 1. Objective

This analysis investigates the contribution of three feature groups to electrical grid stability classification:

- **Reaction Time:** tau1, tau2, tau3, tau4
- **Power:** p2, p3, p4
- **Price Elasticity:** g1, g2, g3, g4

The objective is to determine which groups provide useful predictive information and whether removing any group affects Random Forest performance.

## 2. Experimental Setup

The experiments used the cleaned Electrical Grid Stability dataset containing 10,000 instances, 11 numerical predictors, and the binary target variable `stabf` (stable/unstable).

A Random Forest classifier with 100 trees and random seed 42 was evaluated using stratified 10-fold cross-validation.

Seven feature configurations were tested, including the full baseline, three leave-group-out configurations, and three single-group configurations.

Performance was measured using Accuracy, Precision, Recall, F1-score, and ROC-AUC, with `unstable` treated as the positive class.

## 3. Experimental Results

| Experiment | Feature Configuration | Accuracy | F1-score | ROC-AUC | Accuracy Change |
|---|---|---:|---:|---:|---:|
| E0 | Full Baseline | 92.05% | 0.9385 | 0.9795 | 0.00 pp |
| E1 | Without Reaction Time | 71.33% | 0.7945 | 0.7279 | -20.72 pp |
| E2 | Without Power | 92.48% | 0.9417 | 0.9804 | +0.43 pp |
| E3 | Without Price Elasticity | 76.77% | 0.8251 | 0.8309 | -15.28 pp |
| E4 | Reaction Time Only | 76.32% | 0.8209 | 0.8237 | -15.73 pp |
| E5 | Power Only | 58.78% | 0.7145 | 0.5020 | -33.27 pp |
| E6 | Price Elasticity Only | 70.10% | 0.7832 | 0.7117 | -21.95 pp |


### 3.1. Performance Visualization

Figure 1 compares Accuracy, F1-score, and ROC-AUC across all seven feature configurations.

![Figure 1: Feature Ablation Performance Comparison](../outputs/figures/feature_ablation/performance_comparison.png)

*Figure 1. Performance comparison across seven Random Forest feature configurations.*

Figure 2 shows the accuracy change when each feature group is removed from the full baseline.

![Figure 2: Feature Group Removal Impact](../outputs/figures/feature_ablation/group_removal_impact.png)

*Figure 2. Accuracy changes relative to the full-feature baseline (92.05%).*


## 4. Feature Contribution Analysis

### 4.1. Reaction Time

Removing the Reaction Time group reduced accuracy from 92.05% to 71.33%, a decrease of 20.72 percentage points.

ROC-AUC also decreased from 0.9795 to 0.7279.

Among the three leave-group-out experiments, removing Reaction Time caused the largest performance degradation.

This suggests that Reaction Time provides substantial predictive information for electrical grid stability classification.

### 4.2. Price Elasticity

Removing Price Elasticity reduced accuracy to 76.77%, a decrease of 15.28 percentage points.

ROC-AUC decreased to 0.8309.

These results suggest that Price Elasticity is another important group, although its removal had a smaller impact than removing Reaction Time.

### 4.3. Power

Removing the Power group slightly increased accuracy from 92.05% to 92.48%.

F1-score increased from 0.9385 to 0.9417, while ROC-AUC increased from 0.9795 to 0.9804.

When Power was used independently, the classifier achieved only 58.78% accuracy and a ROC-AUC of 0.5020, close to random discrimination.

These results indicate that Power provides limited predictive information in the evaluated configurations.

However, the small improvement after removing Power does not establish that these features are inherently harmful or unnecessary across all models and datasets.

### 4.4. Combined Feature Contribution

Reaction Time alone achieved 76.32% accuracy, while Price Elasticity alone achieved 70.10%.

Combining the two groups produced 92.48% accuracy, substantially higher than either group alone.

This suggests that the two groups contain complementary predictive information.

However, the experiment does not directly establish a causal interaction between these features.

## 5. Key Findings

1. Reaction Time was the most influential group under leave-group-out evaluation, producing the largest accuracy reduction when removed.

2. Price Elasticity also contributed substantially to the model's predictive performance.

3. Power showed limited standalone predictive ability, with ROC-AUC close to 0.5.

4. The combination of Reaction Time and Price Elasticity achieved the highest accuracy among the seven evaluated configurations.

## 6. Limitations

The experiments were conducted using a single Random Forest configuration and one stratified 10-fold cross-validation run with seed 42.

Consequently, the observed 0.43-percentage-point improvement after removing Power has not been established as statistically significant.

Feature ablation also measures predictive contribution conditional on the remaining features. Therefore, its results should not be interpreted as direct evidence of physical causality.

Additional evaluation using repeated cross-validation, alternative random seeds, or other classifier architectures would help assess the robustness of these findings.

## 7. Conclusion

The feature ablation experiments indicate that Reaction Time and Price Elasticity are the principal predictive feature groups for the evaluated Random Forest classifier.

The eight-feature configuration combining these groups achieved the best observed performance, with 92.48% accuracy, an F1-score of 0.9417, and a ROC-AUC of 0.9804.

The Power group contributed relatively little predictive value in the tested configurations.

Therefore, the eight-feature configuration is a promising candidate for further evaluation, rather than a definitively superior feature set.