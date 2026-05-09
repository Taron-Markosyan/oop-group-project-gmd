package am.aua.glucosediary;

import java.util.ArrayList;
import javax.swing.*;
import java.awt.*;
import java.io.File;

public class TableView extends JPanel {
    private ArrayList<GlucoseEntry> tableData;

    public void renderTable() {
        this.removeAll();
        this.setLayout(new BorderLayout());

        JPanel contentWrapper = new JPanel();
        contentWrapper.setLayout(new BorderLayout());

        JPanel tableGrid = new JPanel();
        int rows = tableData.size() + 1;
        tableGrid.setLayout(new GridLayout(rows, 6, 0, 10));

        String[] headers = {"Ամսաթիվ", "Ժամ", "Շաքար", "Նշում", ""};
        Color headerColor = new Color(178, 34, 52);

        for (String title : headers) {
            JLabel headerLabel = new JLabel(title, JLabel.CENTER);
            headerLabel.setOpaque(true);
            headerLabel.setBackground(headerColor);
            headerLabel.setForeground(Color.WHITE);
            tableGrid.add(headerLabel);
        }

        for (GlucoseEntry entry : tableData) {
            tableGrid.add(new JLabel(entry.getDate(), JLabel.CENTER));
            tableGrid.add(new JLabel(entry.getTime(), JLabel.CENTER));
            tableGrid.add(new JLabel(String.valueOf(entry.getGlucoseLevel()), JLabel.CENTER));
            tableGrid.add(new JLabel(entry.getNotes(), JLabel.CENTER));

            JButton deleteBtn = new JButton("Ջնջել");
            deleteBtn.addActionListener(e -> {
                tableData.remove(entry);
                renderTable();
            });
            deleteBtn.setBackground(headerColor);
            deleteBtn.setForeground(Color.WHITE);
            tableGrid.add(deleteBtn);
        }

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JButton csvButton = new JButton("Export Excel (CSV)");
        csvButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int response = fileChooser.showSaveDialog(this);

            if (response == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();

                if (!file.getName().endsWith(".csv")) {
                    file = new File(file.getAbsolutePath() + ".csv");
                }

                ExportManager exporter = new ExportManager(tableData);
                exporter.exportToCSV(file);
            }
        });
        JButton pdfButton = new JButton("Export PDF");
        buttonPanel.add(csvButton);
        buttonPanel.add(pdfButton);

        contentWrapper.add(tableGrid, BorderLayout.NORTH);
        contentWrapper.add(buttonPanel, BorderLayout.SOUTH);

        JPanel centeredContainer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centeredContainer.add(contentWrapper);

        this.add(centeredContainer, BorderLayout.NORTH);

        this.revalidate();
        this.repaint();
    }

    public void updateTable(ArrayList<GlucoseEntry> newEntries) {
        this.tableData = newEntries;
        renderTable();
    }
}
