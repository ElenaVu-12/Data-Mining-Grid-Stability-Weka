
package grid.p1;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

public class FeatureAblationCharts {

    private static final int W = 1400;
    private static final int H = 760;

    private record Result(
            String id, double accuracy, double f1,
            double auc, double delta) {}

    public static void main(String[] args) throws Exception {
        Path input = Path.of(
            "outputs/metrics/feature_ablation.csv");

        Path output = Path.of(
            "outputs/figures/feature_ablation");

        Files.createDirectories(output);

        List<Result> results = loadResults(input);

        createPerformanceChart(results,
            output.resolve("performance_comparison.png"));

        createRemovalChart(results,
            output.resolve("group_removal_impact.png"));

        System.out.println(
            "\nW2.3 VISUALIZATION COMPLETED");
    }

    private static List<Result> loadResults(Path file)
            throws Exception {

        List<String> lines = Files.readAllLines(file);

        if (lines.size() != 8) {
            throw new IllegalStateException(
                "Expected 7 experiments plus CSV header");
        }

        List<Result> results = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String[] c = lines.get(i).split(",", -1);

            if (c.length != 9 ||
                    !c[0].equals("E" + (i - 1))) {
                throw new IllegalStateException(
                    "Invalid CSV row: " + i);
            }

            results.add(new Result(
                c[0],
                Double.parseDouble(c[3]),
                Double.parseDouble(c[6]),
                Double.parseDouble(c[7]),
                Double.parseDouble(c[8])
            ));
        }

        System.out.println(
            "Loaded " + results.size() + " experiments");

        return results;
    }

    private static Graphics2D setup(BufferedImage image) {
        Graphics2D g = image.createGraphics();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, W, H);

        return g;
    }

    private static void title(
            Graphics2D g, String heading, String subtitle) {

        g.setColor(new Color(35, 45, 60));
        g.setFont(new Font("SansSerif", Font.BOLD, 30));
        g.drawString(heading, 90, 60);

        g.setFont(new Font("SansSerif", Font.PLAIN, 17));
        g.setColor(new Color(105, 110, 120));
        g.drawString(subtitle, 90, 94);
    }

    private static void createPerformanceChart(
            List<Result> results, Path file) throws Exception {

        BufferedImage image = new BufferedImage(
            W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = setup(image);

        title(g, "Feature Ablation: Model Performance",
            "Random Forest | 10-fold CV | Seed 42");

        int left = 120, right = 1320;
        int top = 170, bottom = 620;
        int plotHeight = bottom - top;

        Color[] colors = {
            new Color(55, 110, 190),
            new Color(40, 150, 130),
            new Color(220, 150, 65)
        };

        String[] legends = {
            "Accuracy (%)", "F1-score (x100)",
            "ROC-AUC (x100)"
        };

        // Legend
        for (int j = 0; j < 3; j++) {
            int x = 780 + j * 185;
            g.setColor(colors[j]);
            g.fillRect(x, 120, 16, 16);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font(
                "SansSerif", Font.PLAIN, 14));
            g.drawString(legends[j], x + 22, 134);
        }

        // Y-axis grid
        for (int value = 0; value <= 100; value += 20) {
            int y = bottom -
                value * plotHeight / 100;

            g.setColor(new Color(225, 230, 235));
            g.drawLine(left, y, right, y);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font(
                "SansSerif", Font.PLAIN, 16));
            g.drawString(value + "%", 70, y + 5);
        }

        int groupWidth = (right - left) / 7;

        for (int i = 0; i < results.size(); i++) {
            Result r = results.get(i);

            double[] values = {
                r.accuracy(), r.f1() * 100,
                r.auc() * 100
            };

            int center = left +
                groupWidth * i + groupWidth / 2;

            for (int j = 0; j < 3; j++) {
                int x = center - 54 + j * 38;
                int y = bottom - (int) Math.round(
                    values[j] * plotHeight / 100);

                g.setColor(colors[j]);
                g.fillRoundRect(
                    x, y, 31, bottom - y, 5, 5);
            }

            // Show accuracy above each experiment's bars
double highestValue = Math.max(
    r.accuracy(),
    Math.max(r.f1() * 100, r.auc() * 100)
);

String accuracyLabel = String.format(
    Locale.US, "Acc: %.2f%%", r.accuracy()
);

g.setFont(new Font("SansSerif", Font.BOLD, 14));

// Highlight E2 (best observed accuracy)
g.setColor(
    r.id().equals("E2")
        ? new Color(20, 130, 90)
        : Color.DARK_GRAY
);

int labelWidth = g.getFontMetrics()
        .stringWidth(accuracyLabel);

int labelY = bottom - (int) Math.round(
    highestValue * plotHeight / 100
) - 12;

g.drawString(
    accuracyLabel,
    center - labelWidth / 2,
    labelY
);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font(
                "SansSerif", Font.BOLD, 18));
            g.drawString(r.id(), center - 12, 654);
        }

        g.setColor(new Color(100, 100, 100));
        g.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g.drawString(
            "Performance metrics scaled to 0-100 for visualization",
            120, 715);

        ImageIO.write(image, "png", file.toFile());
        g.dispose();

        System.out.println("Saved: " + file);
    }

    private static void createRemovalChart(
            List<Result> results, Path file) throws Exception {

        BufferedImage image = new BufferedImage(
            W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = setup(image);

        title(g, "Impact of Removing Feature Groups",
    String.format(
        Locale.US,
        "Accuracy change relative to E0 (%.2f%%)",
        results.get(0).accuracy()
    )
);

        int left = 180, right = 1300;
        int top = 170, bottom = 600;
        int plotHeight = bottom - top;

        // Display range: -25 to +5 percentage points
        double max = 5.0;
        double min = -25.0;

        for (int value = -25; value <= 5; value += 5) {
            int y = top + (int) Math.round(
                (max - value) /
                (max - min) * plotHeight);

            g.setColor(new Color(225, 230, 235));
            g.drawLine(left, y, right, y);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font(
                "SansSerif", Font.PLAIN, 16));
            g.drawString(value + " pp", 95, y + 5);
        }

        int zeroY = top + (int) Math.round(
            max / (max - min) * plotHeight);

        g.setColor(Color.DARK_GRAY);
        g.setStroke(new BasicStroke(2));
        g.drawLine(left, zeroY, right, zeroY);

        String[] labels = {
            "Remove Reaction Time",
            "Remove Power",
            "Remove Price Elasticity"
        };

        Color[] colors = {
            new Color(210, 90, 90),
            new Color(45, 155, 125),
            new Color(135, 105, 190)
        };

        for (int i = 0; i < 3; i++) {
            double delta = results.get(i + 1).delta();

            int center = 370 + i * 365;

            int valueY = top + (int) Math.round(
                (max - delta) /
                (max - min) * plotHeight);

            int barTop = Math.min(zeroY, valueY);
            int height = Math.abs(valueY - zeroY);

            g.setColor(colors[i]);
            g.fillRoundRect(
                center - 65, barTop, 130,
                Math.max(height, 2), 6, 6);

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font(
                "SansSerif", Font.BOLD, 20));

            String value = String.format(
                Locale.US, "%+.2f pp", delta);

            int labelY = delta >= 0
                ? valueY - 13 : valueY + 28;

            g.drawString(value, center - 50, labelY);

            g.setFont(new Font(
                "SansSerif", Font.PLAIN, 17));
            g.drawString(
                labels[i], center - 105, 650);
        }

        ImageIO.write(image, "png", file.toFile());
        g.dispose();

        System.out.println("Saved: " + file);
    }
}
