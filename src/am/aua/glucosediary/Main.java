package am.aua.glucosediary;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        DiaryManager manager = new DiaryManager();

        // example entries
        manager.addEntry(new GlucoseEntry(1, "2026-02-20", "16:05", 6.5, "insulin"));
        manager.addEntry(new GlucoseEntry(2, "2026-04-04", "16:00", 5.8, "insulin"));

        TableView view = new TableView();

        view.updateTable(manager.getAllEntries());

        JFrame frame = new JFrame("Glucose Monitoring Diary");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        frame.add(view);

        frame.setVisible(true);
    }
}
