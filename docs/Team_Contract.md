
# Team Technical Contract

## 1. Dataset
- Source: UCI Electrical Grid Stability
- Raw file: Data_for_UCI_named.csv
- Target: stabf
- Classes: stable, unstable
- Exclude stab from model input (target leakage).
- p1: To be confirmed by the team.

## 2. Data Format
- Original input: CSV
- Weka input: ARFF
- Class attribute: stabf (nominal)
- Feature attributes: numeric

## 3. Models
- Model 1: Logistic Regression
- Model 2: Random Forest
- Implementation: Java + Weka

## 4. Model Interface
- Input: weka.core.Instances
- Common interface: GridModel
- Methods: getName(), createClassifier()

## 5. Evaluation Protocol
- Stratified train/test split: 80/20
- Random seed: 42
- Stratified 10-fold CV on training data
- Positive class: unstable
- Primary metric: F1-score (unstable)
- Other metrics: Accuracy, Precision, Recall,
  ROC-AUC, Training Time, Prediction Time
- Fit preprocessing only on the training data.
- Keep the final test set independent.

## 6. Git Workflow
- main: Reviewed, integrated code
- feature/data: Hue Lan
- feature/framework: Quang Thinh
- feature/evaluation: Minh Anh

Each member works on their own branch
and submits a Pull Request before merging.
