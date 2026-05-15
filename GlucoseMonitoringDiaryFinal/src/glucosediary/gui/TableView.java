package glucosediary.gui;

import glucosediary.core.GlucoseEntry;
import glucosediary.core.DiaryManager;
import glucosediary.export.ExportManager;
import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;
import java.io.File;

public class TableView extends DiaryView {
    private DiaryManager diary;
    private GraphView graphView;

    public TableView(DiaryManager diary, GraphView graphView) {
        this.diary = diary;
        this.graphView = graphView;
        setBackground(EntryFormPanel.BG);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    /**
     * Concrete implementation of the abstract refreshView() method
     * defined in DiaryView. Rebuilds the table from the current entries.
     */

    public void refreshView() {
        this.removeAll();

        // Table grid

        JPanel tableGrid = new JPanel();
        int rows = entries.size() + 1;
        tableGrid.setLayout(new GridLayout(rows, 5, 0, 8));
        tableGrid.setBackground(EntryFormPanel.BG);
        int gridHeight = rows * 45;
        tableGrid.setPreferredSize(new Dimension(EntryFormPanel.COLUMN_WIDTH, gridHeight));
        tableGrid.setMaximumSize(new Dimension(EntryFormPanel.COLUMN_WIDTH, gridHeight));
        tableGrid.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Header row

        String[] headers = {"Date", "Time", "Glucose", "Notes", ""};
        for (String title : headers) {
            JLabel headerLabel = new JLabel(title, JLabel.CENTER);
            headerLabel.setOpaque(true);
            headerLabel.setBackground(EntryFormPanel.RED);
            headerLabel.setForeground(Color.WHITE);
            headerLabel.setFont(new Font("Arial", Font.BOLD, 13));
            headerLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
            tableGrid.add(headerLabel);
        }

        // Data rows

        for (GlucoseEntry entry : entries) {
            tableGrid.add(makeCell(entry.getDate()));
            tableGrid.add(makeCell(entry.getTime()));
            tableGrid.add(makeCell(String.valueOf(entry.getGlucoseLevel())));
            tableGrid.add(makeCell(entry.getNotes()));

            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 6));
            actionPanel.setBackground(EntryFormPanel.BG);

            JButton editBtn = new JButton("Edit");
            editBtn.setFont(new Font("Arial", Font.BOLD, 11));
            editBtn.setBackground(EntryFormPanel.NAVY);
            editBtn.setForeground(Color.WHITE);
            editBtn.setFocusPainted(false);
            editBtn.setBorderPainted(false);
            editBtn.setOpaque(true);
            editBtn.setPreferredSize(new Dimension(54, 24));
            editBtn.setMargin(new Insets(0, 0, 0, 0));

            editBtn.addActionListener(e -> {
                JTextField dateField = new JTextField(entry.getDate());
                JTextField timeField = new JTextField(entry.getTime());
                JTextField glucoseField = new JTextField(String.valueOf(entry.getGlucoseLevel()));
                JTextField notesField = new JTextField(entry.getNotes());

                JPanel editFormPanel = new JPanel(new GridLayout(4, 2, 5, 5));
                editFormPanel.add(new JLabel("Date:"));
                editFormPanel.add(dateField);
                editFormPanel.add(new JLabel("Time:"));
                editFormPanel.add(timeField);
                editFormPanel.add(new JLabel("Glucose:"));
                editFormPanel.add(glucoseField);
                editFormPanel.add(new JLabel("Notes:"));
                editFormPanel.add(notesField);

                int result = JOptionPane.showConfirmDialog(this, editFormPanel,
                        "Edit Glucose Entry", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                if (result == JOptionPane.OK_OPTION) {
                    try {
                        // Parse the number first so if it fails, nothing gets updated
                        double newLevel = Double.parseDouble(glucoseField.getText());

                        // Update all fields
                        entry.setDate(dateField.getText());
                        entry.setTime(timeField.getText());
                        entry.setGlucoseLevel(newLevel);
                        entry.setNotes(notesField.getText());

                        refreshView();
                        graphView.setEntries(diary.getAllEntries());
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Please enter a valid number for the glucose level.");
                    }
                }
            });

            JButton deleteBtn = new JButton("Delete");
            deleteBtn.setFont(new Font("Arial", Font.BOLD, 11));
            deleteBtn.setBackground(EntryFormPanel.RED);
            deleteBtn.setForeground(Color.WHITE);
            deleteBtn.setFocusPainted(false);
            deleteBtn.setBorderPainted(false);
            deleteBtn.setOpaque(true);
            deleteBtn.setPreferredSize(new Dimension(60, 24));
            deleteBtn.setMargin(new Insets(0, 0, 0, 0));

            deleteBtn.addActionListener(e -> {
                diary.deleteEntry(entry);
                setEntries(diary.getAllEntries());
                graphView.setEntries(diary.getAllEntries());
            });

            actionPanel.add(editBtn);
            actionPanel.add(deleteBtn);
            tableGrid.add(actionPanel);
        }

        // Export buttons

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttonPanel.setBackground(EntryFormPanel.BG);
        buttonPanel.setPreferredSize(new Dimension(EntryFormPanel.COLUMN_WIDTH, 50));
        buttonPanel.setMaximumSize(new Dimension(EntryFormPanel.COLUMN_WIDTH, 50));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton csvButton = makeExportButton("Export Excel (CSV)");
        csvButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int response = fileChooser.showSaveDialog(this);
            if (response == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                if (!file.getName().endsWith(".csv")) {
                    file = new File(file.getAbsolutePath() + ".csv");
                }
                ExportManager exporter = new ExportManager(entries);
                exporter.exportToCSV(file);
            }
        });

        JButton pdfButton = makeExportButton("Export Graph");
        pdfButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int response = fileChooser.showSaveDialog(this);
            if (response == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                if (!file.getName().endsWith(".png")) {
                    file = new File(file.getAbsolutePath() + ".png");
                }
                ExportManager exporter = new ExportManager(entries);
                exporter.exportGraphAsImage(graphView, file);
            }
        });

        JButton importButton = makeExportButton("Import CSV");
        importButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int response = fileChooser.showOpenDialog(this);
            if (response == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                ExportManager importer = new ExportManager(entries);
                ArrayList<GlucoseEntry> imported = importer.importFromCSV(file);

                // Add each imported entry to the diary, then refresh both views
                for (GlucoseEntry entry : imported) {
                    diary.addEntry(entry);
                }
                setEntries(diary.getAllEntries());
                graphView.setEntries(diary.getAllEntries());
            }
        });

        buttonPanel.add(csvButton);
        buttonPanel.add(pdfButton);
        buttonPanel.add(importButton);

        this.add(tableGrid);
        this.add(Box.createVerticalStrut(15));
        this.add(buttonPanel);

        this.revalidate();
        this.repaint();
    }

    private JLabel makeCell(String text) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setForeground(new Color(40, 40, 40));
        label.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        return label;
    }

    private JButton makeExportButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(EntryFormPanel.NAVY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(180, 36));
        return button;
    }
}