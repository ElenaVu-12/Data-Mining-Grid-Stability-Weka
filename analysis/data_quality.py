
import csv

# Read the raw dataset
with open(
    "data/raw/Data_for_UCI_named.csv",
    "r",
    encoding="utf-8-sig"
) as file:
    reader = csv.DictReader(file)

    columns = reader.fieldnames
    rows = list(reader)

# Display dataset dimensions
print("Dataset shape:", (len(rows), len(columns)))

# Display attribute names
print("\nColumn names:")
print(columns)

# Display the first five records
print("\nFirst 5 rows:")
for row in rows[:5]:
    print(row)


# Step 2: Check missing values

print("\n--- Missing Values Checking ---")

missing_counts = {}

for column in columns:
    missing_count = 0

    for row in rows:
        value = row[column]

        if value is None or value.strip() == "":
            missing_count += 1

    missing_counts[column] = missing_count

for column, count in missing_counts.items():
    print(f"{column}: {count} missing values")

print("\nTotal missing values:", sum(missing_counts.values()))


# Step 3: Check duplicate records

print("\n--- Duplicate Records Checking ---")

# Convert each row into a tuple for comparison
row_tuples = [
    tuple(row[column] for column in columns)
    for row in rows
]

# Count duplicate records
duplicate_count = len(row_tuples) - len(set(row_tuples))

print("Total duplicate records:", duplicate_count)


import math

# Step 4: Check invalid values

print("\n--- Invalid Values Checking ---")

numeric_columns = [col for col in columns if col != "stabf"]

invalid_counts = {}

# Check numeric attributes
for column in numeric_columns:
    invalid_count = 0

    for row in rows:
        value = row[column]

        # Missing values were checked in Step 2
        if value is None or value.strip() == "":
            continue

        try:
            number = float(value)

            if not math.isfinite(number):
                invalid_count += 1

        except ValueError:
            invalid_count += 1

    invalid_counts[column] = invalid_count

# Check class labels
valid_labels = {"stable", "unstable"}

invalid_labels = sum(
    1 for row in rows
    if row["stabf"] is not None
    and row["stabf"].strip() != ""
    and row["stabf"] not in valid_labels
)

# Display results
for column, count in invalid_counts.items():
    print(f"{column}: {count} invalid values")

print("stabf:", invalid_labels, "invalid labels")

print(
    "\nTotal invalid values:",
    sum(invalid_counts.values()) + invalid_labels
)


# Step 5: Check power consistency

print("\n--- Power Consistency Checking ---")

inconsistent_count = 0
max_difference = 0

for row in rows:
    p1 = float(row["p1"])
    p2 = float(row["p2"])
    p3 = float(row["p3"])
    p4 = float(row["p4"])

    # Calculate the expected value of p1
    expected_p1 = -(p2 + p3 + p4)

    # Calculate the difference
    difference = abs(p1 - expected_p1)

    max_difference = max(max_difference, difference)

    # Allow a small floating-point tolerance
    if difference > 1e-6:
        inconsistent_count += 1

print("Inconsistent records:", inconsistent_count)
print("Maximum difference:", max_difference)


# Step 6: Check target consistency

print("\n--- Target Consistency Checking ---")

mismatch_count = 0
zero_count = 0

for row in rows:
    stab = float(row["stab"])
    actual_label = row["stabf"].strip()

    if stab < 0:
        expected_label = "stable"
    elif stab > 0:
        expected_label = "unstable"
    else:
        zero_count += 1
        continue

    if actual_label != expected_label:
        mismatch_count += 1

print("Label mismatches:", mismatch_count)
print("Zero stability values:", zero_count)


# Step 7: Outlier Detection using IQR

print("\n--- Outlier Detection (IQR Method) ---")

# Calculate percentile using linear interpolation
def percentile(values, p):
    values = sorted(values)
    n = len(values)

    if n == 0:
        raise ValueError("Cannot calculate percentile of empty data")

    position = (n - 1) * p
    lower = int(position)
    upper = min(lower + 1, n - 1)

    fraction = position - lower

    return (
        values[lower] * (1 - fraction)
        + values[upper] * fraction
    )


# Check all numeric attributes in the raw dataset
for column in numeric_columns:
    values = [float(row[column]) for row in rows]

    q1 = percentile(values, 0.25)
    q3 = percentile(values, 0.75)

    iqr = q3 - q1

    lower_bound = q1 - 1.5 * iqr
    upper_bound = q3 + 1.5 * iqr

    outlier_count = sum(
        1 for value in values
        if value < lower_bound or value > upper_bound
    )

    print(f"{column}: {outlier_count} outliers")
