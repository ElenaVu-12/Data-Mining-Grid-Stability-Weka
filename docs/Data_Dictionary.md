
# Data Dictionary – Electrical Grid Stability

## 1. Dataset Overview

- Dataset: Electrical Grid Stability Simulated Data
- Source: UCI Machine Learning Repository
- Instances: 10,000
- Original attributes: 14
- Task: Binary classification
- Target: `stabf` (stable / unstable)

## 2. Original Attributes

| Attribute | Type | Description | Usage |
|---|---|---|---|
| tau1 | Numeric | Reaction time of participant 1 | Input |
| tau2 | Numeric | Reaction time of participant 2 | Input |
| tau3 | Numeric | Reaction time of participant 3 | Input |
| tau4 | Numeric | Reaction time of participant 4 | Input |
| p1 | Numeric | Power produced by participant 1 | Removed |
| p2 | Numeric | Power consumed by participant 2 | Input |
| p3 | Numeric | Power consumed by participant 3 | Input |
| p4 | Numeric | Power consumed by participant 4 | Input |
| g1 | Numeric | Price elasticity coefficient of participant 1 | Input |
| g2 | Numeric | Price elasticity coefficient of participant 2 | Input |
| g3 | Numeric | Price elasticity coefficient of participant 3 | Input |
| g4 | Numeric | Price elasticity coefficient of participant 4 | Input |
| stab | Numeric | Numerical stability indicator | Removed |
| stabf | Nominal | Grid stability class: stable or unstable | Target |

## 3. Preprocessing Decisions

Two attributes were excluded:

- `p1`: Redundant because `p1 = -(p2 + p3 + p4)`.
- `stab`: Directly determines `stabf`, so retaining it would cause target leakage.

No records were removed. No missing-value imputation or feature scaling was applied.

## 4. Processed Dataset

The processed dataset contains:

- 10,000 instances
- 11 numerical input features
- 1 nominal target (`stabf`)
- 12 attributes in total

### Feature Groups

| Group | Features |
|---|---|
| Reaction Time | tau1, tau2, tau3, tau4 |
| Power | p2, p3, p4 |
| Price Elasticity | g1, g2, g3, g4 |

### Class Distribution

| Class | Records | Percentage |
|---|---:|---:|
| Stable | 3,620 | 36.20% |
| Unstable | 6,380 | 63.80% |

## 5. Output Files

- `data/processed/grid_clean.csv`
- `data/processed/grid_clean.arff`

Both files contain the same 10,000 records and 12 attributes. The ARFF file is used as the standard input for model training and evaluation.
