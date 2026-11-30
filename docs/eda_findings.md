# Exploratory Data Analysis (EDA) Findings

## 1. Dataset Overview

The Electrical Grid Stability dataset contains 10,000 records and 14 original attributes.

For the classification task, 11 numerical input features were selected:

- **Reaction Time:** `tau1`, `tau2`, `tau3`, `tau4`
- **Power:** `p2`, `p3`, `p4`
- **Price Elasticity:** `g1`, `g2`, `g3`, `g4`

The target variable is `stabf`, with two classes: `stable` and `unstable`.

The numerical stability output `stab` is excluded to prevent target leakage because the class label is directly determined by its sign. The feature `p1` is excluded because it can be calculated from `p2`, `p3`, and `p4`.

## 2. Class Distribution

| Class | Count | Percentage |
|---|---:|---:|
| Stable | 3,620 | 36.20% |
| Unstable | 6,380 | 63.80% |
| **Total** | **10,000** | **100%** |

The dataset shows a moderate class imbalance, with approximately 1.76 unstable records for every stable record.

Since the unstable class is more common, accuracy alone may not fully represent the performance of a classification model. Precision, Recall, and F1-score should also be considered during model evaluation.

**Figure:** `outputs/figures/eda/class_distribution.png`

## 3. Descriptive Statistics

Descriptive statistics were calculated for all 11 numerical input features, including minimum, maximum, mean, median, and standard deviation.

| Feature Group | Approximate Range | Mean | Standard Deviation |
|---|---|---|---|
| Reaction Time (tau1–tau4) | 0.5 to 10.0 | 5.25 | 2.74255 |
| Power (p2–p4) | -2.0 to -0.5 | -1.25 | 0.43304 |
| Price Elasticity (g1–g4) | 0.05 to 1.0 | 0.525 | 0.27426 |

The mean and median values are nearly identical across all features, suggesting relatively symmetric distributions without strong skewness.

Features within the same group also have very similar means and standard deviations. Together with the histograms, these results suggest approximately uniform marginal distributions, which is consistent with the simulated nature of the dataset.

The feature groups have different numerical ranges and scales. Therefore, differences in standard deviation should not be interpreted as differences in predictive importance.

**Output:** `outputs/metrics/feature_summary.csv`

**Output:** `outputs/metrics/feature_summary.csv`

## 4. Feature Distribution Analysis

Histograms were generated for all 11 input features using 20 bins per feature.

The reaction time, power, and price elasticity features display approximately uniform distributions, with relatively similar frequencies across their value ranges.

No strong peaks or obvious skewness were observed in the histograms. This pattern is consistent with the simulated nature of the dataset.

However, visual inspection alone cannot confirm that the features follow a uniform probability distribution.

**Figure:** `outputs/figures/eda/feature_histograms.png`

## 5. Correlation Analysis

Pearson correlation coefficients were calculated between the 11 selected input features.

The correlation matrix shows that all off-diagonal coefficients have absolute values below 0.02.

Notable values include:

| Feature Pair | Pearson Correlation |
|---|---:|
| p2 – g4 | +0.019817 |
| p2 – g2 | -0.018032 |
| tau1 – tau4 | -0.017265 |

These results indicate very weak linear relationships between the selected predictors.

Therefore, there is no evidence of strong pairwise linear multicollinearity among these 11 features.

However, low Pearson correlation does not imply that the features are statistically independent or that nonlinear relationships are absent.

No additional features were removed based on the correlation analysis alone.

**Outputs:**

- `outputs/metrics/correlation_matrix.csv`
- `outputs/figures/eda/correlation_heatmap.png`

## 6. Feature vs Target Analysis

The mean values of each input feature were compared between the stable and unstable classes.

### 6.1 Reaction Time

| Feature | Stable Mean | Unstable Mean | Difference |
|---|---:|---:|---:|
| tau1 | 4.394799 | 5.735239 | +1.340440 |
| tau2 | 4.353362 | 5.758752 | +1.405391 |
| tau3 | 4.385360 | 5.740601 | +1.355241 |
| tau4 | 4.378495 | 5.744485 | +1.365990 |

All four reaction time features have higher mean values in the unstable class.

Among these features, `tau2` has the largest absolute mean difference (+1.405391).

This suggests an association between higher reaction time values and unstable grid conditions in the simulated dataset.

### 6.2 Power

| Feature | Stable Mean | Unstable Mean | Difference |
|---|---:|---:|---:|
| p2 | -1.253549 | -1.247987 | +0.005562 |
| p3 | -1.249626 | -1.250212 | -0.000585 |
| p4 | -1.236902 | -1.257431 | -0.020530 |

The mean values of the power features are very similar between the two classes.

The largest absolute difference is observed in `p4`, but it remains small compared with the reaction time differences in their respective units.

These results do not establish whether the power features are useful or unimportant for classification, since their predictive contribution may depend on nonlinear relationships or interactions.

### 6.3 Price Elasticity

| Feature | Stable Mean | Unstable Mean | Difference |
|---|---:|---:|---:|
| g1 | 0.453035 | 0.565832 | +0.112797 |
| g2 | 0.445872 | 0.569897 | +0.124025 |
| g3 | 0.440618 | 0.572879 | +0.132261 |
| g4 | 0.450390 | 0.567334 | +0.116943 |

All four price elasticity features have higher mean values in the unstable class.

The largest mean difference is observed in `g3` (+0.132261).

This indicates an association between higher price elasticity values and the unstable class in the observed dataset.

### 6.4 Interpretation

The class-based comparison reveals clearer mean differences in the reaction time and price elasticity feature groups than in the power feature group.

However, mean differences alone do not measure feature importance or establish causal relationships.

Further model-based evaluation is needed to determine the actual predictive contribution of each feature group.

**Outputs:**

- `outputs/metrics/feature_by_class.csv`
- `outputs/figures/eda/feature_vs_target.png`

## 7. Overall EDA Findings

The exploratory analysis provides the following findings:

1. The dataset contains a moderate class imbalance, with 63.80% unstable and 36.20% stable records.
2. The selected numerical features display approximately uniform marginal distributions.
3. Pairwise Pearson correlations between the selected predictors are very weak, with all absolute coefficients below 0.02.
4. Reaction time and price elasticity features have consistently higher mean values in the unstable class.
5. Power features show relatively small differences in class means.

These findings provide useful context for the classification stage.

The subsequent modeling phase should evaluate both classes using appropriate classification metrics rather than relying on accuracy alone.

All 11 selected predictors will be retained for the initial modeling experiments. Their predictive contributions can be investigated later through feature-group ablation.

The EDA results are descriptive and should not be treated as evidence of causal relationships or definitive feature importance.