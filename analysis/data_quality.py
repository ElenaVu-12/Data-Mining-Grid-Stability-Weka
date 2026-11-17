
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
