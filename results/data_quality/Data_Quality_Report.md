# Data Quality Report

## 1. Dataset Overview

The Electrical Grid Stability Simulated Data dataset contains 10,000 records and 14 attributes, including 12 numerical input attributes and two stability-related outputs (`stab` and `stabf`).

## 2. Data Quality Assessment

The following checks were performed on the original dataset:

| Quality Check | Result |
|---|---|
| Missing Values | 0 |
| Duplicate Records | 0 |
| Invalid Values | 0 |
| Power Consistency Violations | 0 |
| Target Label Mismatches | 0 |
| Zero Stability Values | 0 |
| Outliers (IQR Method) | 0 |

### Power Consistency

The dataset was checked using the relationship:

`p1 = -(p2 + p3 + p4)`

All records satisfied this relationship within a tolerance of `1e-6`. The maximum absolute difference was approximately `6.22e-15`, which can be attributed to floating-point precision.

### Target Consistency

The stability labels were checked against the numerical stability values:

- `stab < 0`: stable
- `stab > 0`: unstable

No label mismatches or zero stability values were found.

### Outlier Detection

The IQR method with a multiplier of 1.5 was applied to all 13 numerical attributes. No values were identified outside the calculated IQR bounds.

## 3. Conclusion

The dataset passed all performed data quality checks. No missing values, duplicate records, invalid values, or IQR outliers were detected. Therefore, no row removal or missing-value imputation is required based on these findings.

For the classification task, `stab` will be excluded to prevent target leakage, while `p1` will be excluded because it is mathematically redundant. The resulting model dataset will contain 11 numerical features and one nominal target (`stabf`).

The original dataset will remain unchanged.