
package grid.p1;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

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
    }
}
