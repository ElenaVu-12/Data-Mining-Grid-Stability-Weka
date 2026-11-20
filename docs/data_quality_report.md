# Data Quality Report

## 1. Dataset Overview

The Electrical Grid Stability Simulated Data dataset contains 10,000 records and 14 attributes, including 12 numerical input attributes and two stability-related outputs (`stab` and `stabf`).

## 2. Data Quality Assessment

The dataset was examined using Java to identify missing values, duplicate records, invalid values, power inconsistencies, target label mismatches, and statistical outliers.

| Quality Check | Result |
|---|---|
| Missing Values | 0 |
| Duplicate Records | 0 |
| Invalid Values | 0 |
| Power Consistency Violations | 0 |
| Target Label Mismatches | 0 |
| Zero Stability Values | 0 |
| Outliers (1.5 × IQR) | 1 (`p1`) |

### Power Consistency

The power attributes were checked using the equation:

`p1 = -(p2 + p3 + p4)`

No records violated the equation within the specified tolerance of `1e-6`.

### Target Consistency

The categorical target `stabf` was verified against the numerical stability value `stab`. No mismatches or zero stability values were detected.

### Outlier Detection

The 1.5 × IQR method was applied to all 13 numerical attributes.

One outlier was detected in `p1`, with a value of approximately 1.58259, below the lower bound of 1.62212.

The record was retained because it satisfies the power consistency constraint, and there is insufficient evidence to classify it as an invalid observation.

## 3. Conclusion

The dataset passed the missing-value, duplicate, invalid-value, power-consistency, and target-consistency checks. One statistical outlier was detected in `p1`.

No records were removed, and no missing-value imputation was required.

For classification, `p1` will be excluded because it is mathematically redundant, while `stab` will be excluded to prevent target leakage.

The original dataset will remain unchanged.