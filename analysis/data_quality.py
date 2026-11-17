
import pandas as pd

# Load the original dataset
df = pd.read_csv("data/raw/Data_for_UCI_named.csv")

# Check dataset dimensions
print("Dataset shape:", df.shape)

# Display the first five records
print("\nFirst 5 rows:")
print(df.head())

# Check column names and data types
print("\nDataset information:")
df.info()
