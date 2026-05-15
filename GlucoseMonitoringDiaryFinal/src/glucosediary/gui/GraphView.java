package glucosediary.gui;

import glucosediary.core.GlucoseEntry;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;

public class GraphView extends DiaryView {
    private final double MAX_LEVEL = 30.0;
    private static final int MAX_DISPLAY_ENTRIES = 10;

    // Margins for axis labels

    private static final int MARGIN_LEFT = 75;
    private static final int MARGIN_BOTTOM = 55;
    private static final int MARGIN_TOP = 15;
    private static final int MARGIN_RIGHT = 30;

    // Colors for drawing

    private Color lowDotColor;
    private Color normalDotColor;
    private Color highDotColor;
    private Color bandColor;
    private Color lineColor;

    public GraphView() {
        initColors();
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(EntryFormPanel.COLUMN_WIDTH, 320));
        setMaximumSize(new Dimension(EntryFormPanel.COLUMN_WIDTH, 320));
        setAlignmentX(Component.CENTER_ALIGNMENT);
        setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
    }

    private void initColors() {
        // Status calculation with colors

        lowDotColor = Color.YELLOW;
        normalDotColor = Color.GREEN;
        highDotColor = Color.RED;

        bandColor = new Color(0, 255, 0, 20);

        lineColor = Color.LIGHT_GRAY;
    }

    /**
     * Concrete implementation of the abstract refreshView() method
     * defined in DiaryView. Triggers a repaint to redraw the graph.
     */

    public void refreshView() {
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int totalWidth = getWidth();
        int totalHeight = getHeight();

        // Calculates the actual chart area

        int chartLeft = MARGIN_LEFT;
        int chartTop = MARGIN_TOP;
        int chartRight = totalWidth - MARGIN_RIGHT;
        int chartBottom = totalHeight - MARGIN_BOTTOM;
        int graphWidth = chartRight - chartLeft;
        int graphHeight = chartBottom - chartTop;

        g2.setFont(new Font("Arial", Font.PLAIN, 11));
        int numYLabels = 5;
        for (int i = 0; i <= numYLabels - 1; i++) {
            double labelValue = (MAX_LEVEL * i) / (numYLabels - 1);
            int y = chartBottom - (int) ((labelValue / MAX_LEVEL) * graphHeight);

            g2.setColor(new Color(220, 220, 220));
            g2.drawLine(chartLeft, y, chartRight, y);

            g2.setColor(Color.DARK_GRAY);
            g2.drawString(String.format("%.1f", labelValue), 35, y + 4);
        }

        // Y-axis name

        g2.setColor(new Color(40, 40, 40));
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        String yAxisName = "Glucose (mmol/L)";
        AffineTransform originalTransform = g2.getTransform();
        int yLabelX = 15;
        int yLabelY = chartTop + graphHeight / 2 + g2.getFontMetrics().stringWidth(yAxisName) / 2;
        g2.rotate(-Math.PI / 2, yLabelX, yLabelY);
        g2.drawString(yAxisName, yLabelX, yLabelY);
        g2.setTransform(originalTransform);

        // X-axis name

        g2.setColor(new Color(40, 40, 40));
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        String xAxisName = "Date & Time";
        int xNameWidth = g2.getFontMetrics().stringWidth(xAxisName);
        g2.drawString(xAxisName, chartLeft + (graphWidth - xNameWidth) / 2, totalHeight - 12);

        double topOfBand = chartBottom - ((7.8 / MAX_LEVEL) * graphHeight);
        double bottomOfBand = chartBottom - ((3.9 / MAX_LEVEL) * graphHeight);

        // Green background

        g2.setColor(bandColor);
        g2.fillRect(chartLeft, (int) topOfBand, graphWidth, (int) (bottomOfBand - topOfBand));

        if (entries == null || entries.size() == 0) {
            g2.setColor(Color.GRAY);
            g2.drawString("No entries yet", totalWidth / 2 - 40, totalHeight / 2);
            return;
        }

        /**
         * The diary still has all entries,but the visual window is limited.
         * Shows only the most recent MAX_DISPLAY_ENTRIES entries.
         */

        int totalInDiary = entries.size();
        int startIndex = 0;
        if (totalInDiary > MAX_DISPLAY_ENTRIES) {
            startIndex = totalInDiary - MAX_DISPLAY_ENTRIES;
        }
        int displayCount = totalInDiary - startIndex;

        if (startIndex > 0) {
            g2.setColor(Color.GRAY);
            g2.setFont(new Font("Arial", Font.ITALIC, 11));
            String hint = "Showing last " + MAX_DISPLAY_ENTRIES + " of " + totalInDiary + " entries";
            g2.drawString(hint, chartLeft, chartTop + 12);
        }

        double previousX = -1;
        double previousY = -1;

        for (int displayIndex = 0; displayIndex < displayCount; displayIndex++) {
            GlucoseEntry entry = entries.get(startIndex + displayIndex);
            double glucoseLevel = entry.getGlucoseLevel();
            double pixelY = chartBottom - ((glucoseLevel / MAX_LEVEL) * graphHeight);

            if (pixelY < chartTop) pixelY = chartTop;
            if (pixelY > chartBottom) pixelY = chartBottom;

            double pixelX = chartLeft + ((double) (displayIndex + 1) / (displayCount + 1)) * graphWidth;

            if (previousX != -1 && previousY != -1) {
                g2.setColor(lineColor);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine((int) previousX, (int) previousY, (int) pixelX, (int) pixelY);
            }

            // Status calculation for dot color

            Color currentDotColor;
            if (glucoseLevel < 3.9) {
                currentDotColor = lowDotColor;
            } else if (glucoseLevel <= 7.8) {
                currentDotColor = normalDotColor;
            } else {
                currentDotColor = highDotColor;
            }

            // Draws the colored dot

            g2.setColor(currentDotColor);
            g2.fillOval((int) pixelX - 6, (int) pixelY - 6, 12, 12);

            g2.setColor(Color.DARK_GRAY);
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            String label = entry.getDate() + " " + entry.getTime();
            int labelWidth = g2.getFontMetrics().stringWidth(label);
            g2.drawString(label, (int) pixelX - labelWidth / 2, chartBottom + 18);

            previousX = pixelX;
            previousY = pixelY;
        }
    }
}