
package grid.p1;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Arrays;
import java.util.Locale;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class ExploratoryAnalysis {

    public static void main(String[] args) throws Exception {

        // Step 1: Load the raw dataset
        Path dataPath = Path.of(
            args.length > 0
                ? args[0]
                : "data/raw/Data_for_UCI_named.csv"
        );

        List<String> lines = Files.readAllLines(dataPath);

        // Step 2: Read the column names
        String header = lines.get(0).replace("\uFEFF", "");
        String[] columns = header.split(",", -1);

        // Remove quotation marks from column names
        for (int i = 0; i < columns.length; i++) {
            columns[i] = columns[i].replace("\"", "").trim();
        }

        // Step 3: Find the target column
        int targetIndex = Arrays.asList(columns).indexOf("stabf");

        if (targetIndex == -1) {
            throw new IllegalArgumentException(
                "Target column stabf not found"
            );
        }

        // Step 4: Count class labels
        int stableCount = 0;
        int unstableCount = 0;

        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            String[] values = line.split(",", -1);

            if (values.length != columns.length) {
                throw new IllegalArgumentException(
                    "Invalid column count at line " + (i + 1)
                );
            }

            String label = values[targetIndex]
                    .replace("\"", "").trim();

            if (label.equals("stable")) {
                stableCount++;
            } else if (label.equals("unstable")) {
                unstableCount++;
            } else {
                throw new IllegalArgumentException(
                    "Unexpected label: " + label
                );
            }
        }

        // Step 5: Calculate percentages
        int total = stableCount + unstableCount;

        double stablePercentage =
                (double) stableCount / total * 100;

        double unstablePercentage =
                (double) unstableCount / total * 100;

        // Step 6: Display results
        System.out.println("--- Class Distribution Analysis ---");

        System.out.println("Total records: " + total);

        System.out.printf(
            Locale.US,
            "stable: %d (%.2f%%)%n",
            stableCount,
            stablePercentage
        );

        System.out.printf(
            Locale.US,
            "unstable: %d (%.2f%%)%n",
            unstableCount,
            unstablePercentage
        );


        // Step 1.2: Class Distribution Visualization

        // Create output directory
        Path outputDir = Path.of("outputs/figures/eda");
        Files.createDirectories(outputDir);

        // Create an image (900 x 450 pixels)
        BufferedImage image = new BufferedImage(
            900, 450, BufferedImage.TYPE_INT_RGB
        );

        Graphics2D g = image.createGraphics();

        // Improve text and shape quality
        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // White background
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 900, 450);

        // Chart title
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString("Electrical Grid - Class Distribution", 75, 55);

        // Chart data
        String[] labels = {"Stable", "Unstable"};
        int[] counts = {stableCount, unstableCount};
        double[] percentages = {
            stablePercentage, unstablePercentage
        };

        Color[] colors = {
            new Color(59, 130, 246),
            new Color(245, 158, 11)
        };

        // Draw horizontal bars
        int startX = 190;
        int maxWidth = 480;
        int barHeight = 55;

        for (int i = 0; i < labels.length; i++) {

            int y = 140 + i * 130;

            int barWidth = (int) Math.round(
                maxWidth * percentages[i] / 100.0
            );

            // Class label
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.drawString(labels[i], 75, y + 35);

            // Draw bar
            g.setColor(colors[i]);
            g.fillRect(startX, y, barWidth, barHeight);

            // Display count and percentage
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.PLAIN, 16));

            String valueText = String.format(
                Locale.US,
                "%d (%.2f%%)",
                counts[i],
                percentages[i]
            );

            g.drawString(
                valueText, startX + barWidth + 12, y + 35
            );
        }

        // Draw percentage axis
        g.setColor(Color.GRAY);
        g.setFont(new Font("Arial", Font.PLAIN, 13));

        for (int p = 0; p <= 100; p += 20) {
            int x = startX + maxWidth * p / 100;
            g.drawString(p + "%", x - 12, 405);
        }

        g.dispose();

        // Save the chart
        Path chartPath = outputDir.resolve(
            "class_distribution.png"
        );

        ImageIO.write(image, "png", chartPath.toFile());

        System.out.println("\nChart saved to: " + chartPath);



        // Step 2.1: Descriptive Statistics

        System.out.println("\n--- Feature Descriptive Statistics ---");

        // Define the 11 input features
        String[] edaFeatures = {
            "tau1", "tau2", "tau3", "tau4",
            "p2", "p3", "p4",
            "g1", "g2", "g3", "g4"
        };

        // Prepare CSV output
        StringBuilder summary = new StringBuilder();
        summary.append("Feature,Min,Max,Mean,Median,StdDev\n");

        for (String feature : edaFeatures) {

            // Find feature index
            int index = Arrays.asList(columns).indexOf(feature);

            if (index < 0) {
                throw new IllegalArgumentException(
                    "Feature not found: " + feature
                );
            }

            // Collect all values
            List<Double> values = new java.util.ArrayList<>();

            for (int i = 1; i < lines.size(); i++) {

                if (lines.get(i).isBlank()) {
                    continue;
                }

                String[] fields = lines.get(i).split(",", -1);

                double value = Double.parseDouble(
                    fields[index].replace("\"", "").trim()
                );

                values.add(value);
            }

            // Sort values
            java.util.Collections.sort(values);

            int n = values.size();

            // Minimum and maximum
            double min = values.get(0);
            double max = values.get(n - 1);

            // Mean
            double sum = 0;

            for (double value : values) {
                sum += value;
            }

            double mean = sum / n;

            // Median
            double median;

            if (n % 2 == 0) {
                median = (
                    values.get(n / 2 - 1) +
                    values.get(n / 2)
                ) / 2.0;
            } else {
                median = values.get(n / 2);
            }

            // Sample standard deviation
            double squaredDiff = 0;

            for (double value : values) {
                squaredDiff += Math.pow(value - mean, 2);
            }

            double stdDev = Math.sqrt(squaredDiff / (n - 1));

            // Print results
            System.out.printf(
                Locale.US,
                "%-6s Min: %.4f Max: %.4f Mean: %.4f Median: %.4f SD: %.4f%n",
                feature, min, max, mean, median, stdDev
            );

            // Add one row to the CSV summary
            summary.append(String.format(
                Locale.US,
                "%s,%.6f,%.6f,%.6f,%.6f,%.6f%n",
                feature, min, max, mean, median, stdDev
            ));
        }

        // Save descriptive statistics
        Path metricsDir = Path.of("outputs/metrics");
        Files.createDirectories(metricsDir);

        Path summaryPath = metricsDir.resolve("feature_summary.csv");

        Files.writeString(summaryPath, summary.toString());

        System.out.println("\nSummary saved to: " + summaryPath);

    }
}
