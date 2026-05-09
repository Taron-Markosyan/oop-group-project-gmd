package am.aua.glucosediary;

import java.io.*;
import java.util.ArrayList;

public class ExportManager {
    private ArrayList<GlucoseEntry> data;

    public ExportManager(ArrayList<GlucoseEntry> data) {
        this.data = data;
    }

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

        } catch (IOException e) {
            System.out.println("An error occurred while writing to the file.");
        }
    }

    public void exportToPDF(File file) {
        // Temporary placeholder for PDF export logic
        System.out.println("PDF Exporting to: " + file.getAbsolutePath());
    }
}
