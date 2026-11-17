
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
