
import csv
from pathlib import Path

# Step 1: Define file paths
ROOT = Path(__file__).resolve().parents[1]

input_path = ROOT / "data/raw/Data_for_UCI_named.csv"
output_path = ROOT / "data/processed/grid_model_input.csv"

# Step 2: Select features and target
features = [
    "tau1", "tau2", "tau3", "tau4",
    "p2", "p3", "p4",
    "g1", "g2", "g3", "g4"
]

target = "stabf"
selected_columns = features + [target]

# Step 3: Read raw data
with open(input_path, "r", encoding="utf-8-sig", newline="") as file:
    reader = csv.DictReader(file)

    # Check that all required columns exist
    missing_columns = [
        col for col in selected_columns
        if col not in reader.fieldnames
    ]

    if missing_columns:
        raise ValueError(f"Missing columns: {missing_columns}")

    # Keep only selected attributes
    cleaned_rows = [
        {col: row[col] for col in selected_columns}
        for row in reader
    ]

# Step 4: Export the processed CSV
output_path.parent.mkdir(parents=True, exist_ok=True)

with open(output_path, "w", encoding="utf-8", newline="") as file:
    writer = csv.DictWriter(file, fieldnames=selected_columns)

    writer.writeheader()
    writer.writerows(cleaned_rows)

# Step 5: Display results
print("--- Data Preprocessing ---")
print("Original dataset:", input_path.name)
print("Removed columns: p1, stab")
print("Number of features:", len(features))
print("Target:", target)
print("Processed dataset shape:", (len(cleaned_rows), len(selected_columns)))
print("Saved to:", output_path)
