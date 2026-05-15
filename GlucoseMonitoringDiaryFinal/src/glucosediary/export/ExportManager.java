package glucosediary.export;

import glucosediary.core.GlucoseEntry;
import glucosediary.core.InvalidEntryException;
import glucosediary.gui.GraphView;
import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Handles exporting diary data to external files and importing it back.
 * Supports CSV (read + write) and PNG (write only).
 */

public class ExportManager {
    private ArrayList<GlucoseEntry> data;

    public ExportManager(ArrayList<GlucoseEntry> data) {
        this.data = data;
    }

    /**
     * Exports the diary as a comma-separated values (CSV) file.
     */

    public void exportToCSV(File file) {
        try {
            FileWriter writer = new FileWriter(file);
            writer.write("sep=,\n");
            writer.write("Date,Time,Glucose Level,Notes\n");
            for (GlucoseEntry entry : data) {
                String line = entry.getDate() + "," +
                        entry.getTime() + "," +
                        "\"" + entry.getGlucoseLevel() + "\"" + "," +
                        entry.getNotes() + "\n";
                writer.write(line);
            }
            writer.close();

            JOptionPane.showMessageDialog(null,
                    "CSV file saved successfully:\n" + file.getAbsolutePath(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not save the CSV file:\n" + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Exports the current graph visualization as a PNG image.
     */

    public void exportGraphAsImage(GraphView graphView, File file) {
        try {
            int width = graphView.getWidth();
            int height = graphView.getHeight();
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

            Graphics2D g2 = image.createGraphics();
            graphView.paint(g2);
            g2.dispose();

            ImageIO.write(image, "png", file);

            JOptionPane.showMessageDialog(null,
                    "Graph image saved successfully:\n" + file.getAbsolutePath(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not save the graph image:\n" + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Imports glucose entries from a CSV file previously exported by this app.
     * Expected format:
     *   Line 1: sep=, (Excel separator hint — skipped)
     *   Line 2: header row (skipped)
     *   Other lines: Date,Time,"GlucoseLevel",Notes
     *
     * Returns the list of successfully imported entries.
     * Lines that fail to parse or validate are skipped silently and counted.
     * The user receives a summary dialog at the end.
     */

    public ArrayList<GlucoseEntry> importFromCSV(File file) {
        ArrayList<GlucoseEntry> imported = new ArrayList<>();
        int skipped = 0;

        try {
            Scanner scanner = new Scanner(file);
            int lineNumber = 0;

            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                lineNumber++;

                // Skip the "sep=," and header lines
                if (lineNumber == 1 || lineNumber == 2) {
                    continue;
                }

                // Skip empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Try to parse this line into an entry
                GlucoseEntry entry = parseLine(line);
                if (entry == null) {
                    skipped++;
                    continue;
                }

                imported.add(entry);
            }

            scanner.close();

            // Show summary to the user
            String message = "Imported " + imported.size() + " entries successfully.";
            if (skipped > 0) {
                message += "\nSkipped " + skipped + " invalid lines.";
            }
            JOptionPane.showMessageDialog(null,
                    message,
                    "Import Complete",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not find the file:\n" + e.getMessage(),
                    "Import Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        return imported;
    }

    /**
     * Parses a single CSV line into a GlucoseEntry.
     * Handles both plain CSV format and the Excel-style format with =" prefix.
     * Returns null if the line is malformed or the entry fails validation.
     */

    private GlucoseEntry parseLine(String line) {
        // Split by comma
        String[] parts = line.split(",");

        // Need at least 3 parts (date, time, glucose). Notes is optional.
        if (parts.length < 3) {
            return null;
        }

        String date = stripQuotes(parts[0].trim());
        String time = stripQuotes(parts[1].trim());
        String glucoseText = stripQuotes(parts[2].trim());

        // Notes is everything from parts[3] onward, joined back with commas
        // (in case the original notes contained commas)
        String notes = "";
        if (parts.length >= 4) {
            StringBuilder notesBuilder = new StringBuilder();
            for (int i = 3; i < parts.length; i++) {
                if (notesBuilder.length() > 0) {
                    notesBuilder.append(",");
                }
                notesBuilder.append(parts[i].trim());
            }
            notes = stripQuotes(notesBuilder.toString().trim());
        }

        // Parse glucose level
        double glucoseLevel;
        try {
            glucoseLevel = Double.parseDouble(glucoseText);
        } catch (NumberFormatException e) {
            return null;
        }

        // Create entry and validate
        GlucoseEntry entry = new GlucoseEntry(date, time, glucoseLevel, notes);
        try {
            entry.validate();
        } catch (InvalidEntryException e) {
            return null;
        }

        return entry;
    }

    /**
     * Removes Excel formula prefix (=) and surrounding double-quote characters.
     * Excel often saves quoted CSV fields as ="value", and we need both stripped.
     */

    private String stripQuotes(String s) {
        if (s == null) return s;
        s = s.trim();

        // Strip Excel's formula prefix: ="value" → "value"
        if (s.startsWith("=") && s.length() > 1) {
            s = s.substring(1);
        }

        // Strip surrounding double quotes: "value" → value
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            s = s.substring(1, s.length() - 1);
        }

        return s;
    }
}