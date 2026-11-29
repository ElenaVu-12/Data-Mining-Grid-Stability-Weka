# Functional & Integration Test Results (P2 — W2.6)

**Tester:** Phạm Quang Thịnh (Person 2 — Java Framework & Pipeline Lead)  
**Environment:** Windows, JDK 17, Apache Maven 3.9.11, Weka 3.8.6  
**Dataset:** `data/processed/grid_clean.arff` (10,000 instances, 12 features, binary target `stabf`, `stab` excluded)

---

## 1. Test Summary

| Test ID | Test Case | Command / Method Tested | Expected Behavior | Status |
| :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Maven Build & Dependency Resolution | `mvn clean compile` | Compiles all `grid.*` packages (`p1`, `data`, `model`, `pipeline`, `evaluation`, `Main`) with zero errors | **PASS** |
| **TC-02** | Relative & Absolute Path Loading | `DataLoader.load("data/processed/grid_clean.arff")` & absolute path | Resolves file paths reliably, rejects missing files or datasets containing leaky `stab`, sets `stabf` class index | **PASS** |
| **TC-03** | End-to-End Training & Serialization | `mvn exec:java "-Dexec.args=train data/processed/grid_clean.arff"` | Trains both `LogisticModel` and `RandomForest` (seed 42) and writes `.model` files to `outputs/models/` | **PASS** |
| **TC-04** | Model Deserialization & Evaluation (`test`) | `mvn exec:java "-Dexec.args=test outputs/models/<MODEL>.model data/processed/grid_clean.arff"` | Reloads binary `.model` files via `ModelSerializer.load()` and evaluates metrics without corruption | **PASS** |
| **TC-05** | Stratified 10-Fold Cross-Validation (`cv`) | `mvn exec:java "-Dexec.args=cv data/processed/grid_clean.arff 42"` | Executes P3's `ModelEvaluator` across 10 stratified folds for both `LogisticModel` and `RandomForest` | **PASS** |
| **TC-06** | Single-Instance Inference (`predict`) | `mvn exec:java "-Dexec.args=predict outputs/models/RANDOM_FOREST.model data/processed/grid_clean.arff 5"` | Loads serialized classifier and outputs predicted labels (`stable`/`unstable`) and class probabilities | **PASS** |
| **TC-07** | Error & Leakage Guard Handling | Missing file path / invalid CLI command / CSV containing `stab` | Exits cleanly with descriptive `FileNotFoundException` or `IllegalStateException` | **PASS** |

---

## 2. Recorded Runtime & Verification Metrics

### A. Training & Serialization (`train` on 10,000 rows)
* **Logistic Regression (`LOGISTIC_REGRESSION.model`):** Trained in **429 ms**; saved cleanly to `outputs/models/LOGISTIC_REGRESSION.model`.
* **Random Forest (`RANDOM_FOREST.model`, 100 trees, seed 42):** Trained in **3,275 ms**; saved cleanly to `outputs/models/RANDOM_FOREST.model`.

### B. Deserialization & Full-Dataset Evaluation (`test` on 10,000 rows)
* **Reloaded `LOGISTIC_REGRESSION.model`:**
  * Accuracy: **81.65%** | Precision: **0.8406** | Recall: **0.8792** | F1: **0.8594** | ROC-AUC: **0.8911**
  * Inference Runtime (10,000 instances): **57 ms**
* **Reloaded `RANDOM_FOREST.model`:**
  * Accuracy: **100.00%** (in-sample training fit) | Precision: **1.0000** | Recall: **1.0000** | F1: **1.0000** | ROC-AUC: **1.0000**
  * Inference Runtime (10,000 instances): **1,200 ms**

### C. Stratified 10-Fold Cross-Validation (`cv`, seed 42)
* **Logistic Regression (`LogisticModel`):**
  * Accuracy: **81.56%** | Precision: **0.8401** | Recall: **0.8781** | F1: **0.8587** | ROC-AUC: **0.8904**
  * Total 10-Fold Runtime: Train **924.801 ms** | Predict **7.243 ms**

### D. Sample Inference Output (`predict`, first 5 instances)
* `Row 1 -> Predicted: unstable | Probabilities [stable=0.0000, unstable=1.0000]`
* `Row 2 -> Predicted: stable   | Probabilities [stable=0.7900, unstable=0.2100]`
* `Row 3 -> Predicted: unstable | Probabilities [stable=0.2000, unstable=0.8000]`
* `Row 4 -> Predicted: unstable | Probabilities [stable=0.0800, unstable=0.9200]`
* `Row 5 -> Predicted: unstable | Probabilities [stable=0.0000, unstable=1.0000]`
* Total Prediction Runtime (5 instances): **9 ms**

---

## 3. Conclusion
All CLI commands (`train`, `test`, `cv`, `predict`), relative/absolute dataset paths, and binary `.model` serialization/deserialization pipelines function as specified with zero runtime errors.