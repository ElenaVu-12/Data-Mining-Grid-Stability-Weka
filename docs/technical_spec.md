# Technical Specification — Electrical Grid Stability Classification

**Project:** Data-Mining-Grid-Stability-Weka  
**Milestone:** W1.11 — Agree on data schema, model interfaces, and evaluation protocol  
**Status:** Proposed shared contract — P1/P2/P3 review required  
**Basis:** P1's validated W1.4 outputs; source code shared from `origin/main` and `origin/feature/model-evaluation` as of 30 November 2026.

## 1. Purpose and scope

The team builds a Java 17/Maven/Weka classification framework to predict whether a simulated electrical grid is **stable** or **unstable**. Week 1 integration (W1.12) requires both Logistic Regression and Random Forest to run successfully on the same processed ARFF dataset. The more complete CLI, model serialization, tuning, and feature-ablation workflows belong to later assigned tasks unless the team explicitly brings them forward.

## 2. Dataset contract (P1 → P2/P3)

| Property | Agreed value |
|---|---|
| Raw input | `data/raw/electrical_grid_stability.csv` |
| Processed CSV | `data/processed/grid_clean.csv` |
| Processed ARFF (canonical training input) | `data/processed/grid_clean.arff` |
| Instances | 10,000 |
| Attributes | 12 = 11 numeric predictors + 1 nominal target |
| Predictors, in order | `tau1`, `tau2`, `tau3`, `tau4`, `p2`, `p3`, `p4`, `g1`, `g2`, `g3`, `g4` |
| Target | `stabf` (nominal values `{stable,unstable}`, last attribute) |
| Class distribution | stable: 3,620 (36.20%); unstable: 6,380 (63.80%) |
| Excluded `stab` | Direct target leakage: `stabf` is determined from the sign of `stab` |
| Excluded `p1` | Mathematically redundant because `p1 = -(p2+p3+p4)` |

P1 validated that the two processed files contain identical data rows and that the ARFF loads in Weka with 10,000 instances and 12 attributes. Raw and processed datasets are retained; records are not dropped and the exported numeric values are not globally scaled or imputed. Dataset paths may be relative to the repository root or absolute.

**ARFF declaration:**

```arff
@RELATION electrical_grid_stability
@ATTRIBUTE tau1 NUMERIC
@ATTRIBUTE tau2 NUMERIC
@ATTRIBUTE tau3 NUMERIC
@ATTRIBUTE tau4 NUMERIC
@ATTRIBUTE p2 NUMERIC
@ATTRIBUTE p3 NUMERIC
@ATTRIBUTE p4 NUMERIC
@ATTRIBUTE g1 NUMERIC
@ATTRIBUTE g2 NUMERIC
@ATTRIBUTE g3 NUMERIC
@ATTRIBUTE g4 NUMERIC
@ATTRIBUTE stabf {stable,unstable}
@DATA
```

## 3. Runtime and build contract

| Component | Observed configuration |
|---|---|
| Language | Java 17 (`maven.compiler.source` and `.target` = `17`) |
| Build | Maven, JAR packaging |
| Maven coordinates | `edu.hcmiu.datamining:grid-stability-weka:1.0-SNAPSHOT` |
| Dependency | `nz.ac.waikato.cms.weka:weka-stable:3.8.6` |
| Execution plugin | `org.codehaus.mojo:exec-maven-plugin:3.1.0` |
| Configured entry point | `grid.Main` — **currently an empty 0-byte tracked file**, not suitable for execution |

For W1.12, run the `grid.evaluation.ModelEvaluator` entry point explicitly on a branch containing the merged code. The full `grid.Main` application is assigned to P2 in W2.5 and is **not a prerequisite** for Week 1 baseline testing.

## 4. Module interfaces and ownership

| Module | Owner | Current interface / contract |
|---|---|---|
| `grid.p1.DataPreprocessor` | P1 | Generates the canonical processed CSV and ARFF |
| `grid.p1.DataQuality` | P1 | Validates source-data quality |
| `grid.p1.ExploratoryAnalysis` | P1 | Produces EDA metrics and figures |
| `grid.data.DataLoader` | P2 | `Instances loadDefault()`; `Instances load(String filePath)` |
| `grid.model.LogisticModel` | P2 | Extends `weka.classifiers.AbstractClassifier`; `buildClassifier`, `classifyInstance`, `distributionForInstance` |
| `grid.model.RandomForestModel` | P3 | Static `RandomForest create(int seed)` |
| `grid.evaluation.ModelEvaluator` | P3 | Static `Evaluation evaluate(Classifier prototype, Instances input, int seed)`; executable `main(String[] args)` |
| `grid.Main` | P2 | W2.5 entry point; placeholder as of source inspection |
| `ModelSerializer`, `TrainingPipeline` | P2 | Later modules; implementation not verified in the reviewed branches |

### 4.1 Data loading

`DataLoader.load(path)` supports `.arff` and `.csv`, checks file existence, rejects a present `stab` attribute, requires a nominal `stabf`, and assigns the class by **name**:

```java
Attribute target = data.attribute("stabf");
data.setClassIndex(target.index());
```

The P2 source declares `package grid.data;`. A previous tree listing located it at `src/main/java/grid/DataLoader.java`; P2 should align the source file path with the package (`src/main/java/grid/data/DataLoader.java`) and verify imports before integration. The loader currently verifies the target and forbidden `stab`, but does **not** enforce all eleven predictor names or their numeric types; the canonical ARFF is the schema authority for W1.12.

### 4.2 Classifiers

Both implementations are compatible with Weka's `weka.classifiers.Classifier` abstraction.

- **Logistic Regression:** `new LogisticModel()` uses Weka `Logistic` with ridge `1.0E-8` and maximum iterations `-1` (until convergence). It provides class probabilities for ROC-AUC.
- **Random Forest:** `RandomForestModel.create(seed)` returns Weka `RandomForest`, sets the seed, and configures 100 iterations/trees. Other parameters remain Weka defaults unless recorded otherwise.

The currently reviewed evaluator uses `new weka.classifiers.functions.Logistic()` directly, **not** P2's `LogisticModel`. Before signing off integrated wrapper compatibility, P2/P3 should agree whether to change the evaluator to `new LogisticModel()` and then run it. This is an integration follow-up, not evidence the baseline has already passed.

## 5. Shared evaluation protocol

| Setting | Shared contract |
|---|---|
| Evaluation | Stratified 10-fold cross-validation |
| Default evaluator seed | 42 (if CLI seed omitted) |
| Fold assignment | Randomize `Instances` with `new Random(seed)`, then `stratify(10)`; same row order and seed across comparisons |
| Model isolation | Fresh copy of the prototype per fold via `AbstractClassifier.makeCopy(prototype)` |
| Training | Fit on the 9 training folds only |
| Evaluation | Predict on each held-out fold; accumulate into Weka `Evaluation` |
| Positive class for reported binary metrics | `unstable` (determined by nominal label, not a hardcoded numeric index) |
| Reported scores | Accuracy, Precision, Recall, F1, ROC-AUC for `unstable`, confusion matrix |
| Runtime | Sum of model-training and per-instance prediction time over 10 folds (milliseconds) |

The existing evaluator also requires `stabf` to be nominal with exactly two values, with no missing labels and at least ten records in each class, and rejects the `stab` column. Output currently goes to the terminal; a comparison CSV is a separate later deliverable.

**Leakage policy:** Any preprocessing that *learns* parameters from the data (such as normalization, feature selection, oversampling, or supervised transformations) must be fitted inside the training fold and applied to its test fold; do not fit such operations globally before cross-validation. If hyperparameters are tuned using CV, a separate unbiased evaluation (for example nested CV or an independent held-out test set) is required for a final generalization estimate.

**Interpretation:** A single-seed CV baseline is suitable for W1.12's functional check. It is not, by itself, a claim that tuned performance generalizes optimally.

## 6. W1.12 integration and acceptance protocol

Use an **integration branch**, not direct merges into `main`, while the code is being verified. Merge P1's `feature/data` and P3's `feature/model-evaluation` into a branch based on the up-to-date `origin/main` (which already contains the reviewed P2 files). Resolve any conflicts without discarding other contributors' work; do not modify original feature branches.

### Required checks

- [ ] The merged branch contains `pom.xml`, `grid_clean.arff`, `DataLoader`, `LogisticModel`, `RandomForestModel`, and `ModelEvaluator`.
- [ ] `mvn clean compile` succeeds with Java 17.
- [ ] `ModelEvaluator` runs Logistic Regression on the processed ARFF.
- [ ] `ModelEvaluator` runs Random Forest on the same processed ARFF.
- [ ] Both use 10 stratified folds and the same seed (42 for the initial test).
- [ ] Both report Accuracy, Precision, Recall, F1, ROC-AUC, and a confusion matrix without runtime errors.
- [ ] The team records the exact invocation, commit, environment, and model results as evidence.
- [ ] P2/P3 confirm the interfaces and any required integration fix.

**Do not mark W1.12 complete until both models have actually executed and the results have been inspected.** Saving/loading serialized models and the full `grid.Main` CLI are not required for the narrowly defined Week 1 baseline milestone.

## 7. Open items requiring team confirmation

1. **P2:** Align `DataLoader.java` with `package grid.data` and confirm the application imports it correctly.
2. **P2/P3:** Integrate and test the `LogisticModel` wrapper rather than evaluating only raw Weka `Logistic`.
3. **P3/All:** Confirm seed 42 and whether all later ablation experiments preserve identical fold assignments.
4. **All:** Confirm the nominal positive-class convention (`unstable`), metric reporting and any future tuning protocol.
5. **P2:** Implement `grid.Main`, `ModelSerializer`, and `TrainingPipeline` on their separately scheduled tasks; these are not assumed complete.

**Team agreement:** P1 [pending] · P2 [pending] · P3 [pending]  
**Last reviewed:** 30 November 2026

## Week 1 Integration Verification (W1.12)

**Test date:** November 30, 2026  
**Integration branch:** `integration/week1`  
**Environment:** Java 17, Weka 3.8.6, Maven

### Integration Results

The code from P1, P2, and P3 was successfully integrated and compiled using Maven.

Both classifiers were evaluated using the processed ARFF dataset containing 10,000 instances and 11 numerical predictors.

Evaluation used stratified 10-fold cross-validation with random seed 42.

| Metric | Logistic Regression | Random Forest |
|---|---:|---:|
| Accuracy | 81.56% | 92.05% |
| Precision (unstable) | 0.8401 | 0.9272 |
| Recall (unstable) | 0.8781 | 0.9500 |
| F1-score (unstable) | 0.8587 | 0.9385 |
| ROC-AUC | 0.8904 | 0.9795 |

The integrated evaluation successfully used the team's DataLoader, LogisticModel, RandomForestModel, and ModelEvaluator.

### Serialization Verification

Both trained classifiers were serialized to `.model` files and successfully deserialized.

Probability predictions from the original and reloaded classifiers were compared on 20 instances per model. All comparisons passed with a numerical tolerance of `1e-12`.

### Conclusion

The first integrated baseline implementation successfully compiled, loaded the processed dataset, evaluated both classification models, and verified model serialization.

The technical integration tests passed. Final integration into the main branch remains subject to team review.
