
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
        : "data/raw/electrical_grid_stability.csv"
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


        // Step 2.2: Feature Distribution Histograms

        System.out.println("\n--- Feature Histograms ---");

        int imageWidth = 1500;
        int imageHeight = 1350;
        int numberOfBins = 20;

        // Create the image
        BufferedImage histImage = new BufferedImage(
            imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB
        );

        Graphics2D hg = histImage.createGraphics();

        hg.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // White background
        hg.setColor(Color.WHITE);
        hg.fillRect(0, 0, imageWidth, imageHeight);

        // Main title
        hg.setColor(Color.BLACK);
        hg.setFont(new Font("Arial", Font.BOLD, 26));
        hg.drawString("Feature Distribution Histograms", 55, 45);

        // Process all 11 features
        for (int f = 0; f < edaFeatures.length; f++) {

            String feature = edaFeatures[f];

            int index = Arrays.asList(columns).indexOf(feature);

            if (index < 0) {
                throw new IllegalArgumentException(
                    "Feature not found: " + feature
                );
            }

            // Collect values of the current feature
            List<Double> values = new java.util.ArrayList<>();

            for (int i = 1; i < lines.size(); i++) {

                String line = lines.get(i);

                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                double value = Double.parseDouble(
                    fields[index].replace("\"", "").trim()
                );

                values.add(value);
            }

            if (values.isEmpty()) {
                throw new IllegalArgumentException(
                    "No data for feature: " + feature
                );
            }

            // Find minimum and maximum
            double min = java.util.Collections.min(values);
            double max = java.util.Collections.max(values);

            // Count frequencies in 20 bins
            int[] frequencies = new int[numberOfBins];

            for (double value : values) {

                int bin = 0;

                if (max > min) {
                    bin = (int) (
                        (value - min) / (max - min) * numberOfBins
                    );
                }

                // Ensure the maximum value stays in the last bin
                bin = Math.max(
                    0, Math.min(bin, numberOfBins - 1)
                );

                frequencies[bin]++;
            }

            // Find the maximum frequency
            int maxFrequency = 1;

            for (int frequency : frequencies) {
                maxFrequency = Math.max(maxFrequency, frequency);
            }

            // Arrange histograms in 3 columns
            int col = f % 3;
            int row = f / 3;

            int left = 30 + col * 490;
            int top = 90 + row * 300;

            int plotX = left + 65;
            int plotY = top + 50;
            int plotWidth = 340;
            int plotHeight = 180;

            // Feature title
            hg.setColor(Color.BLACK);
            hg.setFont(new Font("Arial", Font.BOLD, 19));
            hg.drawString(feature, left + 35, top + 25);

            // Draw bars
            hg.setColor(new Color(59, 130, 246));

            for (int b = 0; b < numberOfBins; b++) {

                int x1 = plotX + b * plotWidth / numberOfBins;
                int x2 = plotX + (b + 1) * plotWidth / numberOfBins;

                int histbarHeight = (int) Math.round(
                    (double) frequencies[b] / maxFrequency
                    * plotHeight
                );

                int y = plotY + plotHeight - histbarHeight;

                hg.fillRect(
                    x1 + 1,
                    y,
                    Math.max(1, x2 - x1 - 2),
                    histbarHeight
                );
            }

            // Draw X and Y axes
            hg.setColor(Color.DARK_GRAY);

            hg.drawLine(
                plotX, plotY + plotHeight,
                plotX + plotWidth, plotY + plotHeight
            );

            hg.drawLine(
                plotX, plotY,
                plotX, plotY + plotHeight
            );

            // Axis labels
            hg.setFont(new Font("Arial", Font.PLAIN, 13));

            String minText = String.format(Locale.US, "%.2f", min);
            String maxText = String.format(Locale.US, "%.2f", max);

            hg.drawString(
                minText, plotX, plotY + plotHeight + 20
            );

            int labelWidth = hg.getFontMetrics()
                    .stringWidth(maxText);

            hg.drawString(
                maxText,
                plotX + plotWidth - labelWidth,
                plotY + plotHeight + 20
            );

            // Show the maximum bin frequency
            hg.drawString(
                "Frequency (max: " + maxFrequency + ")",
                plotX, plotY - 8
            );

            // Display progress
            System.out.println(
                feature + ": " + values.size()
                + " values, " + numberOfBins + " bins"
            );
        }

        // Save histogram image
        hg.dispose();

        Path histogramPath = outputDir.resolve(
            "feature_histograms.png"
        );

        ImageIO.write(
            histImage, "png", histogramPath.toFile()
        );

        System.out.println(
            "\nHistograms saved to: " + histogramPath
        );


        // Step 3.1: Pearson Correlation Matrix

        System.out.println("\n--- Pearson Correlation Analysis ---");

        int featureCount = edaFeatures.length;

        // Find the index of each selected feature
        int[] correlationIndices = new int[featureCount];

        for (int j = 0; j < featureCount; j++) {
            correlationIndices[j] =
                Arrays.asList(columns).indexOf(edaFeatures[j]);

            if (correlationIndices[j] < 0) {
                throw new IllegalArgumentException(
                    "Feature not found: " + edaFeatures[j]
                );
            }
        }

        // Load selected feature values into a matrix
        List<double[]> correlationRows = new java.util.ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            String[] fields = line.split(",", -1);
            double[] rowValues = new double[featureCount];

            for (int j = 0; j < featureCount; j++) {
                rowValues[j] = Double.parseDouble(
                    fields[correlationIndices[j]]
                        .replace("\"", "").trim()
                );
            }

            correlationRows.add(rowValues);
        }

        int sampleCount = correlationRows.size();

        if (sampleCount < 2) {
            throw new IllegalArgumentException(
                "At least two records are required"
            );
        }

        // Calculate the mean of each feature
        double[] correlationMeans = new double[featureCount];

        for (double[] rowValues : correlationRows) {
            for (int j = 0; j < featureCount; j++) {
                correlationMeans[j] += rowValues[j];
            }
        }

        for (int j = 0; j < featureCount; j++) {
            correlationMeans[j] /= sampleCount;
        }

        // Calculate the Pearson correlation matrix
        double[][] correlationMatrix =
            new double[featureCount][featureCount];

        for (int a = 0; a < featureCount; a++) {

            for (int b = a; b < featureCount; b++) {

                double numerator = 0.0;
                double sumSquaredA = 0.0;
                double sumSquaredB = 0.0;

                for (double[] rowValues : correlationRows) {

                    double diffA =
                        rowValues[a] - correlationMeans[a];

                    double diffB =
                        rowValues[b] - correlationMeans[b];

                    numerator += diffA * diffB;
                    sumSquaredA += diffA * diffA;
                    sumSquaredB += diffB * diffB;
                }

                double denominator = Math.sqrt(
                    sumSquaredA * sumSquaredB
                );

                double correlation = denominator == 0.0
                    ? Double.NaN
                    : numerator / denominator;

                correlationMatrix[a][b] = correlation;
                correlationMatrix[b][a] = correlation;
            }
        }

        // Prepare correlation matrix CSV
        StringBuilder correlationCsv = new StringBuilder();

        correlationCsv.append("Feature");

        for (String feature : edaFeatures) {
            correlationCsv.append(",").append(feature);
        }

        correlationCsv.append("\n");

        // Print and save correlation values
        for (int a = 0; a < featureCount; a++) {

            correlationCsv.append(edaFeatures[a]);

            System.out.printf("%-6s", edaFeatures[a]);

            for (int b = 0; b < featureCount; b++) {

                double correlation = correlationMatrix[a][b];

                System.out.printf(
                    Locale.US, "%9.4f", correlation
                );

                correlationCsv.append(String.format(
                    Locale.US, ",%.6f", correlation
                ));
            }

            System.out.println();
            correlationCsv.append("\n");
        }

        // Save to the team's metrics directory
        Path correlationDir = Path.of("outputs/metrics");
        Files.createDirectories(correlationDir);

        Path correlationPath =
            correlationDir.resolve("correlation_matrix.csv");

        Files.writeString(
            correlationPath, correlationCsv.toString()
        );

        System.out.println(
            "\nCorrelation matrix saved to: " + correlationPath
        );



        // Step 3.2: Pearson Correlation Heatmap

        System.out.println("\n--- Correlation Heatmap ---");

        int heatmapWidth = 1000;
        int heatmapHeight = 980;
        int heatmapCellSize = 62;

        int heatmapX = 175;
        int heatmapY = 150;

        // Create image
        BufferedImage heatmapImage = new BufferedImage(
            heatmapWidth,
            heatmapHeight,
            BufferedImage.TYPE_INT_RGB
        );

        Graphics2D heatG = heatmapImage.createGraphics();

        heatG.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // White background
        heatG.setColor(Color.WHITE);
        heatG.fillRect(0, 0, heatmapWidth, heatmapHeight);

        // Title
        heatG.setColor(Color.BLACK);
        heatG.setFont(new Font("Arial", Font.BOLD, 25));
        heatG.drawString(
            "Pearson Correlation Heatmap",
            175, 55
        );

        heatG.setFont(new Font("Arial", Font.PLAIN, 15));
        heatG.drawString(
            "Selected 11 numerical features",
            175, 85
        );

        // Draw feature labels
        heatG.setFont(new Font("Arial", Font.BOLD, 15));

        for (int i = 0; i < featureCount; i++) {

            // Column label
            int x = heatmapX + i * heatmapCellSize;

            heatG.drawString(
                edaFeatures[i],
                x + 12,
                heatmapY - 15
            );

            // Row label
            int y = heatmapY + i * heatmapCellSize;

            heatG.drawString(
                edaFeatures[i],
                heatmapX - 65,
                y + heatmapCellSize / 2 + 5
            );
        }

        // Draw heatmap cells
        for (int i = 0; i < featureCount; i++) {

            for (int j = 0; j < featureCount; j++) {

                double correlation = correlationMatrix[i][j];

                // Normalize intensity to [0, 1]
                double intensity = Math.min(
                    1.0,
                    Math.abs(correlation)
                );

                Color cellColor;

                // Positive: white to red
                if (correlation >= 0) {

                    cellColor = new Color(
                        255 - (int) Math.round(55 * intensity),
                        255 - (int) Math.round(205 * intensity),
                        255 - (int) Math.round(205 * intensity)
                    );

                } else {

                    // Negative: white to blue
                    cellColor = new Color(
                        255 - (int) Math.round(205 * intensity),
                        255 - (int) Math.round(165 * intensity),
                        255 - (int) Math.round(55 * intensity)
                    );
                }

                int x = heatmapX + j * heatmapCellSize;
                int y = heatmapY + i * heatmapCellSize;

                // Fill cell
                heatG.setColor(cellColor);

                heatG.fillRect(
                    x, y,
                    heatmapCellSize,
                    heatmapCellSize
                );

                // Draw cell border
                heatG.setColor(new Color(225, 225, 225));

                heatG.drawRect(
                    x, y,
                    heatmapCellSize,
                    heatmapCellSize
                );

                // Display correlation value
                String valueText = String.format(
                    Locale.US, "%.3f", correlation
                );

                heatG.setFont(
                    new Font("Arial", Font.PLAIN, 13)
                );

                // White text for strong correlations
                if (Math.abs(correlation) >= 0.65) {
                    heatG.setColor(Color.WHITE);
                } else {
                    heatG.setColor(Color.BLACK);
                }

                int textWidth = heatG.getFontMetrics()
                    .stringWidth(valueText);

                heatG.drawString(
                    valueText,
                    x + (heatmapCellSize - textWidth) / 2,
                    y + heatmapCellSize / 2 + 5
                );
            }
        }

        // Add legend
        int legendY = 885;

        heatG.setFont(new Font("Arial", Font.PLAIN, 16));

        heatG.setColor(new Color(50, 90, 200));
        heatG.fillRect(190, legendY, 22, 22);

        heatG.setColor(Color.BLACK);
        heatG.drawString("-1 Negative", 222, legendY + 17);

        heatG.setColor(Color.WHITE);
        heatG.fillRect(410, legendY, 22, 22);
        heatG.setColor(Color.GRAY);
        heatG.drawRect(410, legendY, 22, 22);

        heatG.setColor(Color.BLACK);
        heatG.drawString("0 No linear correlation", 442, legendY + 17);

        heatG.setColor(new Color(200, 50, 50));
        heatG.fillRect(705, legendY, 22, 22);

        heatG.setColor(Color.BLACK);
        heatG.drawString("+1 Positive", 737, legendY + 17);

        // Separate the three feature groups
int[] boundaries = {4, 7};

heatG.setColor(new Color(100, 100, 100));

for (int b : boundaries) {
    int x = heatmapX + b * heatmapCellSize;
    int y = heatmapY + b * heatmapCellSize;

    // Vertical separator
    heatG.drawLine(
        x, heatmapY,
        x, heatmapY + featureCount * heatmapCellSize
    );

    // Horizontal separator
    heatG.drawLine(
        heatmapX, y,
        heatmapX + featureCount * heatmapCellSize, y
    );
}

        // Save heatmap
        heatG.dispose();

        Path heatmapPath = Path.of(
            "outputs/figures/eda/correlation_heatmap.png"
        );

        Files.createDirectories(heatmapPath.getParent());

        ImageIO.write(
            heatmapImage,
            "png",
            heatmapPath.toFile()
        );

        System.out.println(
            "Heatmap saved to: " + heatmapPath
        );



        // Step 4.1: Feature vs Target Analysis

        System.out.println("\n--- Feature Means by Class ---");

        {
            int ftFeatureCount = edaFeatures.length;

            // 0 = stable, 1 = unstable
            int[] ftCounts = new int[2];
            double[][] ftSums = new double[2][ftFeatureCount];

            // Find feature indexes
            int[] ftIndices = new int[ftFeatureCount];

            for (int j = 0; j < ftFeatureCount; j++) {
                ftIndices[j] = Arrays.asList(columns)
                        .indexOf(edaFeatures[j]);

                if (ftIndices[j] < 0) {
                    throw new IllegalArgumentException(
                        "Feature not found: " + edaFeatures[j]
                    );
                }
            }

            // Calculate feature sums for each class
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

                String label = fields[targetIndex]
                        .replace("\"", "").trim();

                int classIndex;

                if (label.equals("stable")) {
                    classIndex = 0;
                } else if (label.equals("unstable")) {
                    classIndex = 1;
                } else {
                    throw new IllegalArgumentException(
                        "Invalid class label: " + label
                    );
                }

                ftCounts[classIndex]++;

                for (int j = 0; j < ftFeatureCount; j++) {

                    double value = Double.parseDouble(
                        fields[ftIndices[j]]
                            .replace("\"", "").trim()
                    );

                    ftSums[classIndex][j] += value;
                }
            }

            // Prepare CSV output
            StringBuilder ftCsv = new StringBuilder();

            ftCsv.append(
                "Feature,Stable_Count,Stable_Mean,"
                + "Unstable_Count,Unstable_Mean,"
                + "Mean_Difference\n"
            );

            System.out.println(
                "Stable records: " + ftCounts[0]
            );

            System.out.println(
                "Unstable records: " + ftCounts[1]
            );

            System.out.printf(
                "%-8s %14s %16s %16s%n",
                "Feature", "Stable Mean",
                "Unstable Mean", "Difference"
            );

            for (int j = 0; j < ftFeatureCount; j++) {

                double stableMean =
                    ftSums[0][j] / ftCounts[0];

                double unstableMean =
                    ftSums[1][j] / ftCounts[1];

                double difference =
                    unstableMean - stableMean;

                // Display results
                System.out.printf(
                    Locale.US,
                    "%-8s %14.6f %16.6f %16.6f%n",
                    edaFeatures[j],
                    stableMean,
                    unstableMean,
                    difference
                );

                // Add CSV row
                ftCsv.append(String.format(
                    Locale.US,
                    "%s,%d,%.6f,%d,%.6f,%.6f%n",
                    edaFeatures[j],
                    ftCounts[0],
                    stableMean,
                    ftCounts[1],
                    unstableMean,
                    difference
                ));
            }

            // Save results
            Path ftPath = Path.of(
                "outputs/metrics/feature_by_class.csv"
            );

            Files.createDirectories(ftPath.getParent());

            Files.writeString(
                ftPath,
                ftCsv.toString()
            );

            System.out.println(
                "\nFeature comparison saved to: " + ftPath
            );
        }
        // Step 4.2: Visualize feature means by class
        saveFeatureVsTargetChart(
            Path.of("outputs/metrics/feature_by_class.csv"),
            Path.of("outputs/figures/eda/feature_vs_target.png")
        );
    }


private static void saveFeatureVsTargetChart(
        Path inputCsv, Path outputPath) throws Exception {

    // Read the feature means calculated in Step 4.1
    List<String> csvLines = Files.readAllLines(inputCsv);

    java.util.Map<String, double[]> means =
        new java.util.HashMap<>();

    for (int i = 1; i < csvLines.size(); i++) {
        if (csvLines.get(i).isBlank()) continue;

        String[] fields = csvLines.get(i).split(",");

        means.put(fields[0], new double[] {
            Double.parseDouble(fields[2]), // Stable mean
            Double.parseDouble(fields[4])  // Unstable mean
        });
    }

    // Three groups of input features
    String[][] groups = {
        {"tau1", "tau2", "tau3", "tau4"},
        {"p2", "p3", "p4"},
        {"g1", "g2", "g3", "g4"}
    };

    String[] groupTitles = {
        "Reaction Time",
        "Power",
        "Price Elasticity"
    };

    int[] groupStarts = {210, 530, 810};

    int imageWidth = 1250;
    int imageHeight = 1110;

    BufferedImage img = new BufferedImage(
        imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB
    );

    Graphics2D g = img.createGraphics();

    g.setRenderingHint(
        RenderingHints.KEY_ANTIALIASING,
        RenderingHints.VALUE_ANTIALIAS_ON
    );

    g.setColor(Color.WHITE);
    g.fillRect(0, 0, imageWidth, imageHeight);

    g.setColor(Color.BLACK);
    g.setFont(new Font("Arial", Font.BOLD, 25));
    g.drawString("Feature Means by Stability Class", 70, 45);

    Color stableColor = new Color(59, 130, 246);
    Color unstableColor = new Color(245, 158, 11);

    // Legend
    g.setFont(new Font("Arial", Font.PLAIN, 16));

    g.setColor(stableColor);
    g.fillOval(75, 70, 13, 13);
    g.setColor(Color.BLACK);
    g.drawString("Stable", 96, 83);

    g.setColor(unstableColor);
    g.fillOval(185, 70, 13, 13);
    g.setColor(Color.BLACK);
    g.drawString("Unstable", 206, 83);

    int plotX = 240;
    int plotWidth = 640;

    for (int group = 0; group < groups.length; group++) {

        String[] features = groups[group];
        int startY = groupStarts[group];

        // Calculate a shared scale within each feature group
        double scaleMin = 0.0;
        double scaleMax = 0.0;

        for (String feature : features) {
            double[] pair = means.get(feature);

            if (pair == null) {
                throw new IllegalArgumentException(
                    "Missing feature: " + feature
                );
            }

            scaleMin = Math.min(
                scaleMin, Math.min(pair[0], pair[1])
            );

            scaleMax = Math.max(
                scaleMax, Math.max(pair[0], pair[1])
            );
        }

        // Add 10% padding to the nonzero ends
        if (scaleMin < 0) scaleMin *= 1.10;
        if (scaleMax > 0) scaleMax *= 1.10;

        if (scaleMax == scaleMin) {
            scaleMax = scaleMin + 1.0;
        }

        // Group title
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString(groupTitles[group], 75, startY - 70);

        // Group axis
        int axisY = startY - 25;

        g.setColor(Color.GRAY);
        g.drawLine(plotX, axisY, plotX + plotWidth, axisY);

        g.setFont(new Font("Arial", Font.PLAIN, 13));

        g.drawString(
            String.format(Locale.US, "%.2f", scaleMin),
            plotX, axisY - 8
        );

        g.drawString(
            String.format(Locale.US, "%.2f", scaleMax),
            plotX + plotWidth - 35, axisY - 8
        );

        for (int j = 0; j < features.length; j++) {

            String feature = features[j];
            double[] pair = means.get(feature);

            double stableMean = pair[0];
            double unstableMean = pair[1];

            int y = startY + j * 55;

            // Convert mean values into X positions
            int stableX = plotX + (int) Math.round(
                (stableMean - scaleMin) /
                (scaleMax - scaleMin) * plotWidth
            );

            int unstableX = plotX + (int) Math.round(
                (unstableMean - scaleMin) /
                (scaleMax - scaleMin) * plotWidth
            );

            // Feature label
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.drawString(feature, 90, y + 6);

            // Connecting line
            g.setColor(Color.LIGHT_GRAY);
            g.drawLine(stableX, y, unstableX, y);

            // Stable point
            g.setColor(stableColor);
            g.fillOval(stableX - 6, y - 6, 12, 12);

            // Unstable point
            g.setColor(unstableColor);
            g.fillOval(unstableX - 6, y - 6, 12, 12);

            // Numerical comparison
            double difference = unstableMean - stableMean;

            String result = String.format(
                Locale.US,
                "%.4f / %.4f  (Diff: %+.4f)",
                stableMean, unstableMean, difference
            );

            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.PLAIN, 14));
            g.drawString(result, 910, y + 5);
        }
    }

    g.setColor(Color.DARK_GRAY);
    g.setFont(new Font("Arial", Font.PLAIN, 13));
    g.drawString(
    "Diff = Unstable mean - Stable mean.",
    75, 1045
);

g.drawString(
    "Each feature group uses its own horizontal scale.",
    75, 1070
);

    g.dispose();

    Files.createDirectories(outputPath.getParent());
    ImageIO.write(img, "png", outputPath.toFile());

    System.out.println(
        "\nFeature vs Target chart saved to: " + outputPath
    );
}

}
