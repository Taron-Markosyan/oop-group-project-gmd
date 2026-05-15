package glucosediary;

import glucosediary.core.DiaryManager;
import glucosediary.core.GlucoseEntry;
import glucosediary.gui.EntryFormPanel;
import glucosediary.gui.GraphView;
import glucosediary.gui.TableView;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {

        DiaryManager diary = new DiaryManager();
        diary.addEntry(new GlucoseEntry("2026-05-14", "10:05", 6.5, "insulin"));
        diary.addEntry(new GlucoseEntry("2026-05-14", "11:00", 5.8, "insulin"));

        GraphView graphView = new GraphView();
        TableView tableView = new TableView(diary, graphView);
        EntryFormPanel formPanel = new EntryFormPanel(diary, tableView, graphView);

        tableView.setEntries(diary.getAllEntries());
        graphView.setEntries(diary.getAllEntries());

        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBackground(EntryFormPanel.BG);

        column.add(formPanel);
        column.add(Box.createVerticalStrut(20));
        column.add(tableView);
        column.add(Box.createVerticalStrut(20));
        column.add(graphView);
        column.add(Box.createVerticalStrut(40));

        JScrollPane scrollPane = new JScrollPane(column);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(EntryFormPanel.BG);

        JFrame frame = new JFrame("Glucose Monitoring Diary");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 1000);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(EntryFormPanel.BG);
        frame.add(scrollPane);

        frame.setVisible(true);
        frame.requestFocusInWindow();
    }
}