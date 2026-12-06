# Electrical Grid Stability Prediction

Data Mining Project - IT160IU | 2026-2027

## Overview
This project predicts electrical grid stability using
machine learning algorithms implemented with Java and Weka.

## Dataset
- Source: UCI Machine Learning Repository
- Name: Electrical Grid Stability Simulated Data
- Instances: 10,000
- Task: Binary Classification
- Target: stabf (stable / unstable)

Dataset:
https://archive.ics.uci.edu/dataset/471/electrical+grid+stability+simulated+data

## Machine Learning Models
1. Logistic Regression
2. Random Forest

## Technologies
- Java 17
- Weka 3.8
- Maven
- Java AWT / Java2D (EDA Visualization)

## Team Responsibilities
- Hue Lan (P1): Data Preprocessing, EDA, Feature Analysis
- Quang Thinh (P2): Java Framework, Pipeline, Logistic Regression
- Minh Anh (P3): Random Forest, Model Evaluation

## Build & Run

### 1. Compile the Project
```bash
mvn clean compile
```

### 2. CLI Commands (grid.Main)

- Train & Save Models (train):
```bash
mvn exec:java "-Dexec.args=train data/processed/grid_clean.arff"
```

- Evaluate a Saved Model (test):
```bash
mvn exec:java "-Dexec.args=test outputs/models/LOGISTIC_REGRESSION.model data/processed/grid_clean.arff"
mvn exec:java "-Dexec.args=test outputs/models/RANDOM_FOREST.model data/processed/grid_clean.arff"
```

- Run Stratified 10-Fold Cross-Validation (cv):
```bash
mvn exec:java "-Dexec.args=cv data/processed/grid_clean.arff 42"
```

- Predict on New Instances (predict):
```bash
mvn exec:java "-Dexec.args=predict outputs/models/RANDOM_FOREST.model data/processed/grid_clean.arff 10"
```


