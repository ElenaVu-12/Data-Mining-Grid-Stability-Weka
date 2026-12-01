
package grid.p1;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class DataPreprocessor {

    public static void main(String[] args) throws Exception {

        // Step 1: Define input and output paths
        Path inputPath = Path.of(
            "data/raw/electrical_grid_stability.csv"
        );

        Path outputPath = Path.of(
            "data/processed/grid_clean.csv"
        );

        // Step 2: Load raw dataset
        List<String> lines = Files.readAllLines(inputPath);

        if (lines.isEmpty()) {
            throw new IllegalArgumentException(
                "Input dataset is empty"
            );
        }

        // Step 3: Read and clean column names
        String[] columns = lines.get(0)
                .replace("\uFEFF", "")
                .split(",", -1);

        for (int i = 0; i < columns.length; i++) {
            columns[i] = columns[i]
                    .replace("\"", "").trim();
        }

        // Step 4: Define selected features and target
        String[] selectedColumns = {
            "tau1", "tau2", "tau3", "tau4",
            "p2", "p3", "p4",
            "g1", "g2", "g3", "g4",
            "stabf"
        };

        // Find indexes of the selected columns
        int[] selectedIndices = new int[selectedColumns.length];

        for (int i = 0; i < selectedColumns.length; i++) {

            selectedIndices[i] =
                Arrays.asList(columns).indexOf(selectedColumns[i]);

            if (selectedIndices[i] == -1) {
                throw new IllegalArgumentException(
                    "Column not found: " + selectedColumns[i]
                );
            }
        }

        // Step 5: Prepare cleaned CSV
        StringBuilder cleanedCsv = new StringBuilder();

        // Write the new CSV header
        cleanedCsv.append(
            String.join(",", selectedColumns)
        ).append("\n");

        int recordCount = 0;
        int stableCount = 0;
        int unstableCount = 0;

        // Step 6: Process each record
        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            String[] fields = line.split(",", -1);

            if (fields.length != columns.length) {
                throw new IllegalArgumentException(
                    "Invalid column count at line " + (i + 1)
                );
            }

            String[] selectedValues =
                new String[selectedColumns.length];

            // Extract only the selected columns
            for (int j = 0; j < selectedIndices.length; j++) {

                String value = fields[selectedIndices[j]]
                        .replace("\"", "").trim();

                if (value.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Missing value at line " + (i + 1)
                    );
                }

                if (selectedColumns[j].equals("stabf")) {

                    if (value.equals("stable")) {
                        stableCount++;
                    } else if (value.equals("unstable")) {
                        unstableCount++;
                    } else {
                        throw new IllegalArgumentException(
                            "Invalid class label: " + value
                        );
                    }

                } else {

                    // Verify numeric values without changing them
                    double number = Double.parseDouble(value);

                    if (!Double.isFinite(number)) {
                        throw new IllegalArgumentException(
                            "Invalid numeric value at line " + (i + 1)
                        );
                    }
                }

                selectedValues[j] = value;
            }

            // Write the cleaned record
            cleanedCsv.append(
                String.join(",", selectedValues)
            ).append("\n");

            recordCount++;
        }

        // Step 7: Save cleaned CSV
        Files.createDirectories(outputPath.getParent());

        Files.writeString(
            outputPath,
            cleanedCsv.toString()
        );

        // Step 8: Display results
        System.out.println("--- Data Preprocessing ---");

        System.out.println("Original attributes: " + columns.length);

        System.out.println(
            "Selected attributes: " + selectedColumns.length
        );

        System.out.println("Records: " + recordCount);

        System.out.println("Stable: " + stableCount);
        System.out.println("Unstable: " + unstableCount);

        System.out.println(
            "Removed attributes: p1, stab"
        );

        System.out.println(
            "Cleaned CSV saved to: " + outputPath
        );


        // Step 4.4: Export ARFF

        System.out.println("\n--- ARFF Export ---");

        Path arffPath = Path.of(
            "data/processed/grid_clean.arff"
        );

        StringBuilder arff = new StringBuilder();

        // Define relation name
        arff.append("@RELATION electrical_grid_stability\n\n");

        // Declare the 11 numerical input features
        for (int i = 0; i < selectedColumns.length - 1; i++) {
            arff.append("@ATTRIBUTE ")
                .append(selectedColumns[i])
                .append(" NUMERIC\n");
        }

        // Declare nominal class attribute
        arff.append("@ATTRIBUTE stabf {stable,unstable}\n\n");

        // Start data section
        arff.append("@DATA\n");

        // Reuse cleaned CSV data, excluding its header
        int firstNewline = cleanedCsv.indexOf("\n");

        arff.append(
            cleanedCsv.substring(firstNewline + 1)
        );

        // Save ARFF file
        Files.createDirectories(arffPath.getParent());

        Files.writeString(
            arffPath,
            arff.toString()
        );

        System.out.println(
            "ARFF saved to: " + arffPath
        );

        System.out.println(
            "Attributes: " + selectedColumns.length
        );

        System.out.println(
            "Instances: " + recordCount
        );


        // Step 4.5: Validate CSV and ARFF outputs

        System.out.println("\n--- CSV/ARFF Validation ---");

        {
            // Read both exported files
            List<String> csvLines = Files.readAllLines(outputPath);
            List<String> arffLines = Files.readAllLines(arffPath);

            // Check CSV header
            String expectedHeader = String.join(",", selectedColumns);

            if (csvLines.isEmpty()
                    || !csvLines.get(0).equals(expectedHeader)) {
                throw new IllegalStateException(
                    "CSV header does not match the expected schema"
                );
            }

            // Find the ARFF data section
            int dataStart = arffLines.indexOf("@DATA");

            if (dataStart < 0) {
                throw new IllegalStateException(
                    "ARFF @DATA section not found"
                );
            }

            // Validate ARFF attribute declarations
            List<String> attributes = new java.util.ArrayList<>();

            for (int i = 0; i < dataStart; i++) {
                if (arffLines.get(i).startsWith("@ATTRIBUTE ")) {
                    attributes.add(arffLines.get(i));
                }
            }

            if (attributes.size() != selectedColumns.length) {
                throw new IllegalStateException(
                    "Incorrect number of ARFF attributes"
                );
            }

            for (int j = 0; j < selectedColumns.length - 1; j++) {
                String expected = "@ATTRIBUTE "
                    + selectedColumns[j] + " NUMERIC";

                if (!attributes.get(j).equals(expected)) {
                    throw new IllegalStateException(
                        "Incorrect ARFF attribute: " + selectedColumns[j]
                    );
                }
            }

            if (!attributes.get(attributes.size() - 1)
                    .equals("@ATTRIBUTE stabf {stable,unstable}")) {
                throw new IllegalStateException(
                    "Incorrect ARFF class declaration"
                );
            }

            // Check record counts
            int csvRecords = csvLines.size() - 1;
            int arffRecords = arffLines.size() - dataStart - 1;

            if (csvRecords != arffRecords
                    || csvRecords != recordCount) {
                throw new IllegalStateException(
                    "CSV and ARFF record counts do not match"
                );
            }

            // Compare each record and validate the values
            int validatedStable = 0;
            int validatedUnstable = 0;

            for (int i = 0; i < csvRecords; i++) {

                String csvRow = csvLines.get(i + 1);
                String arffRow = arffLines.get(dataStart + i + 1);

                if (!csvRow.equals(arffRow)) {
                    throw new IllegalStateException(
                        "Data mismatch at record " + (i + 1)
                    );
                }

                String[] fields = csvRow.split(",", -1);

                if (fields.length != selectedColumns.length) {
                    throw new IllegalStateException(
                        "Invalid column count at record " + (i + 1)
                    );
                }

                for (int j = 0; j < fields.length - 1; j++) {
                    double value = Double.parseDouble(fields[j]);

                    if (!Double.isFinite(value)) {
                        throw new IllegalStateException(
                            "Invalid numeric value at record " + (i + 1)
                        );
                    }
                }

                String label = fields[fields.length - 1];

                if (label.equals("stable")) {
                    validatedStable++;
                } else if (label.equals("unstable")) {
                    validatedUnstable++;
                } else {
                    throw new IllegalStateException(
                        "Invalid class label at record " + (i + 1)
                    );
                }
            }

            // Display validation results
            System.out.println("CSV records: " + csvRecords);
            System.out.println("ARFF records: " + arffRecords);
            System.out.println("Attributes: " + attributes.size());
            System.out.println("Stable: " + validatedStable);
            System.out.println("Unstable: " + validatedUnstable);
            System.out.println("CSV/ARFF data match: YES");
            System.out.println("Validation: PASSED");
        }

    }
}
