
package grid.p1;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class DataQuality {

    public static void main(String[] args) throws Exception {

        // Step 1: Get the CSV file path
        Path dataPath = Path.of(
            args.length > 0
                ? args[0]
                : "data/raw/Data_for_UCI_named.csv"
        );

        // Step 2: Read all lines from the CSV file
        List<String> lines = Files.readAllLines(dataPath);

        // Step 3: Get column names from the header
        String header = lines.get(0).replace("\uFEFF", "");
        String[] columns = header.split(",", -1);
        
        for (int i = 0; i < columns.length; i++) {
            columns[i] = columns[i].replace("\"", "").trim();
        }

        // Step 4: Count records and check column counts
        int recordCount = 0;
        int invalidRowLengths = 0;

        for (int i = 1; i < lines.size(); i++) {

            if (lines.get(i).isBlank()) {
                continue;
            }

            recordCount++;

            String[] values = lines.get(i).split(",", -1);

            if (values.length != columns.length) {
                invalidRowLengths++;
            }
        }

        // Step 5: Display results
        System.out.println("--- Dataset Structure Checking ---");

        System.out.println("Records: " + recordCount);
        System.out.println("Attributes: " + columns.length);
        System.out.println("Invalid row lengths: " + invalidRowLengths);

        System.out.println("\nColumn names:");

        for (String column : columns) {
            System.out.println(column);
        }

        // Step 2: Missing Values Checking

        System.out.println("\n--- Missing Values Checking ---");

        // Store the missing value count for each attribute
        int[] missingCounts = new int[columns.length];

        // Go through all records
        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            String[] values = line.split(",", -1);

            // Check every attribute
            for (int j = 0; j < columns.length; j++) {

                if (j >= values.length ||
                    values[j].trim().isEmpty()) {

                    missingCounts[j]++;
                }
            }
        }

        // Display missing values for each attribute
        int totalMissing = 0;

        for (int j = 0; j < columns.length; j++) {

            System.out.println(
                columns[j] + ": " + missingCounts[j]
            );

            totalMissing += missingCounts[j];
        }

        System.out.println(
            "\nTotal missing values: " + totalMissing
        );


        // Step 3: Duplicate Records Checking

        System.out.println("\n--- Duplicate Records Checking ---");

        // Store unique records
        Set<String> uniqueRecords = new HashSet<>();

        int duplicateCount = 0;

        // Iterate through all records (skip header)
        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            // Add the record to the set
            // add() returns false if it already exists
            if (!uniqueRecords.add(line)) {
                duplicateCount++;
            }
        }

        System.out.println(
            "Total duplicate records: " + duplicateCount
        );


        // Step 4: Invalid Values Checking

        System.out.println("\n--- Invalid Values Checking ---");

        // Store invalid value counts for each attribute
        int[] invalidCounts = new int[columns.length];

        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            String[] values = line.split(",", -1);

            // Check that the record has the correct number of columns
            if (values.length != columns.length) {
                throw new IllegalArgumentException(
                    "Invalid number of columns at line " + (i + 1)
                );
            }

            for (int j = 0; j < columns.length; j++) {

                String value = values[j].trim();

                // Remove surrounding CSV quotation marks, if present
                if (value.length() >= 2
                        && value.startsWith("\"")
                        && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1).trim();
                }

                // Missing values were checked in Step 2
                if (value.isEmpty()) {
                    continue;
                }

                // Check the nominal target
                if (columns[j].equals("stabf")) {

                    if (!value.equals("stable")
                            && !value.equals("unstable")) {
                        invalidCounts[j]++;
                    }

                } else {

                    // Check numeric attributes
                    try {
                        double number = Double.parseDouble(value);

                        if (!Double.isFinite(number)) {
                            invalidCounts[j]++;
                        }

                    } catch (NumberFormatException e) {
                        invalidCounts[j]++;
                    }
                }
            }
        }

        // Display invalid values for each attribute
        int totalInvalid = 0;

        for (int j = 0; j < columns.length; j++) {

            System.out.println(
                columns[j] + ": " + invalidCounts[j]
            );

            totalInvalid += invalidCounts[j];
        }

        System.out.println(
            "\nTotal invalid values: " + totalInvalid
        );


        // Step 5: Power Consistency Checking

        System.out.println("\n--- Power Consistency Checking ---");

        // Find the column indexes
        int p1Index = java.util.Arrays.asList(columns).indexOf("p1");
        int p2Index = java.util.Arrays.asList(columns).indexOf("p2");
        int p3Index = java.util.Arrays.asList(columns).indexOf("p3");
        int p4Index = java.util.Arrays.asList(columns).indexOf("p4");

        // Make sure all required columns exist
        if (p1Index < 0 || p2Index < 0 ||
            p3Index < 0 || p4Index < 0) {
            throw new IllegalArgumentException(
                "Missing required power columns"
            );
        }

        int inconsistentCount = 0;
        double maxDifference = 0.0;
        double tolerance = 1e-6;

        // Check every record
        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            String[] values = line.split(",", -1);

            // Convert power attributes to double
            double p1 = Double.parseDouble(
                values[p1Index].replace("\"", "").trim()
            );
            double p2 = Double.parseDouble(
                values[p2Index].replace("\"", "").trim()
            );
            double p3 = Double.parseDouble(
                values[p3Index].replace("\"", "").trim()
            );
            double p4 = Double.parseDouble(
                values[p4Index].replace("\"", "").trim()
            );

            // Calculate expected p1
            double expectedP1 = -(p2 + p3 + p4);

            // Calculate absolute difference
            double difference = Math.abs(p1 - expectedP1);

            // Record the maximum difference
            maxDifference = Math.max(maxDifference, difference);

            // Check consistency using tolerance
            if (difference > tolerance) {
                inconsistentCount++;
            }
        }

        // Display results
        System.out.println(
            "Inconsistent records: " + inconsistentCount
        );
        System.out.println(
            "Maximum difference: " + maxDifference
        );


        // Step 6: Target Consistency Checking

        System.out.println("\n--- Target Consistency Checking ---");

        // Find target-related column indexes
        int stabIndex = java.util.Arrays.asList(columns).indexOf("stab");
        int stabfIndex = java.util.Arrays.asList(columns).indexOf("stabf");

        if (stabIndex < 0 || stabfIndex < 0) {
            throw new IllegalArgumentException(
                "Missing required target columns"
            );
        }

        int mismatchCount = 0;
        int zeroCount = 0;

        // Check every record
        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            String[] values = line.split(",", -1);

            // Read numerical stability value
            double stab = Double.parseDouble(
                values[stabIndex].replace("\"", "").trim()
            );

            // Read actual class label
            String actualLabel = values[stabfIndex]
                    .replace("\"", "").trim();

            String expectedLabel;

            // Determine expected label
            if (stab < 0) {
                expectedLabel = "stable";
            } else if (stab > 0) {
                expectedLabel = "unstable";
            } else {
                zeroCount++;
                continue;
            }

            // Compare actual and expected labels
            if (!actualLabel.equals(expectedLabel)) {
                mismatchCount++;
            }
        }

        // Display results
        System.out.println("Label mismatches: " + mismatchCount);
        System.out.println("Zero stability values: " + zeroCount);


        // Step 7: Outlier Detection using IQR

        System.out.println("\n--- Outlier Detection (IQR Method) ---");

        int totalOutliers = 0;

        // Check all numeric attributes except stabf
        for (int j = 0; j < columns.length; j++) {

            if (columns[j].equals("stabf")) {
                continue;
            }

            // Collect values for the current attribute
            java.util.List<Double> values = new java.util.ArrayList<>();

            for (int i = 1; i < lines.size(); i++) {

                String line = lines.get(i);

                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                double value = Double.parseDouble(
                    fields[j].replace("\"", "").trim()
                );

                values.add(value);
            }

            // Sort values in ascending order
            java.util.Collections.sort(values);

            int n = values.size();

            // Calculate Q1 using linear interpolation
            double pos1 = (n - 1) * 0.25;
            int lower1 = (int) pos1;
            int upper1 = Math.min(lower1 + 1, n - 1);
            double frac1 = pos1 - lower1;

            double q1 = values.get(lower1) * (1 - frac1)
                      + values.get(upper1) * frac1;

            // Calculate Q3 using linear interpolation
            double pos3 = (n - 1) * 0.75;
            int lower3 = (int) pos3;
            int upper3 = Math.min(lower3 + 1, n - 1);
            double frac3 = pos3 - lower3;

            double q3 = values.get(lower3) * (1 - frac3)
                      + values.get(upper3) * frac3;

            // Calculate IQR and outlier bounds
            double iqr = q3 - q1;

            double lowerBound = q1 - 1.5 * iqr;
            double upperBound = q3 + 1.5 * iqr;

            // Display IQR boundaries for p1
        if (columns[j].equals("p1")) {
            System.out.println("\n--- p1 IQR Details ---");
            System.out.println("Q1: " + q1);
            System.out.println("Q3: " + q3);
            System.out.println("IQR: " + iqr);
            System.out.println("Lower bound: " + lowerBound);
            System.out.println("Upper bound: " + upperBound);
        }

            // Count values outside the IQR bounds
            int outlierCount = 0;

            for (double value : values) {

                if (value < lowerBound || value > upperBound) {
                    outlierCount++;


                    //Display detected outlier values for p1
                    if (columns[j].equals("p1")) {
                        System.out.println("Detected outlier value for p1: " + value);
                    }
                }
            }

            totalOutliers += outlierCount;

            System.out.println(
                columns[j] + ": " + outlierCount + " outliers"
            );
        }

        System.out.println(
            "\nTotal outlier values: " + totalOutliers
        );


    } // End of main()
} // End of class DataQuality