package glucosediary.gui;

import glucosediary.core.GlucoseEntry;
import glucosediary.core.DiaryManager;
import glucosediary.core.InvalidEntryException;
import javax.swing.*;
import java.awt.*;

/**
 * A Swing panel that lets the user enter a new glucose data.
 * When the "Add" button is clicked, the entry is added to the DiaryManager
 * and both the TableView and GraphView are refreshed automatically.
 */

public class EntryFormPanel extends JPanel {

    // Design Constants (static so can be shared across the program)

    public static final int COLUMN_WIDTH = 650;
    public static final Color NAVY = new Color(20, 30, 70);
    public static final Color RED = new Color(178, 34, 52);
    public static final Color BG = new Color(245, 245, 245);
    public static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 26);
    public static final Font SUBTITLE_FONT = new Font("Arial", Font.PLAIN, 13);
    public static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 14);
    public static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 13);

    // Placeholders

    private static final String HINT_DATE = "Date (YYYY-MM-DD)";
    private static final String HINT_TIME = "Time (HH:MM)";
    private static final String HINT_GLUCOSE = "Glucose level (mmol/L)";
    private static final String HINT_NOTES = "Notes (e.g. food, insulin)";

    // Field type constants for auto-formatting

    private static final int TYPE_DATE = 1;
    private static final int TYPE_TIME = 2;

    // Instance variables

    private DiaryManager diary;
    private TableView tableView;
    private GraphView graphView;
    private JTextField dateField;
    private JTextField timeField;
    private JTextField glucoseField;
    private JTextField notesField;

    // Constructor

    public EntryFormPanel(DiaryManager diary, TableView tableView, GraphView graphView) {
        this.diary = diary;
        this.tableView = tableView;
        this.graphView = graphView;

        // Stacks rows vertically and uses the app background

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.setBackground(BG);
        this.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title

        JLabel title = new JLabel("Glucose Monitoring Diary");
        title.setFont(TITLE_FONT);
        title.setForeground(NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.add(title);

        this.add(Box.createVerticalStrut(6));

        // Subtitle

        JLabel subtitle = new JLabel("Data is being saved only on your computer");
        subtitle.setFont(SUBTITLE_FONT);
        subtitle.setForeground(RED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        this.add(subtitle);

        this.add(Box.createVerticalStrut(24));

        // Input fields — date and time auto-format on focus lost

        dateField = createFormattedField(HINT_DATE, TYPE_DATE);
        timeField = createFormattedField(HINT_TIME, TYPE_TIME);
        glucoseField = createField(HINT_GLUCOSE);
        notesField = createField(HINT_NOTES);

        this.add(dateField);
        this.add(Box.createVerticalStrut(12));
        this.add(timeField);
        this.add(Box.createVerticalStrut(12));
        this.add(glucoseField);
        this.add(Box.createVerticalStrut(12));
        this.add(notesField);
        this.add(Box.createVerticalStrut(20));

        // Add button

        JButton addButton = new JButton("Add");
        addButton.setFont(BUTTON_FONT);
        addButton.setBackground(RED);
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setBorderPainted(false);
        addButton.setOpaque(true);
        addButton.setMaximumSize(new Dimension(140, 40));
        addButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        addButton.addActionListener(e -> handleAddEntry());
        this.add(addButton);

        // Allow the panel itself to receive focus

        this.setFocusable(true);
    }

    /**
     * Creates a JTextField with similar to placeholder behavior,
     * shows the hint in gray when empty, clears on focus, restores if user leaves it blank.
     */

    private JTextField createField(String hint) {
        JTextField field = new JTextField(hint);
        field.setFont(FIELD_FONT);
        field.setForeground(Color.GRAY);
        field.setMaximumSize(new Dimension(COLUMN_WIDTH, 38));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        field.addFocusListener(new java.awt.event.FocusListener() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(hint)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(hint);
                    field.setForeground(Color.GRAY);
                }
            }
        });

        return field;
    }

    /**
     * Creates a date or time field with auto-formatting on focus lost:
     * 1. Pure digits get separators inserted (e.g. "20260509" -> "2026-05-09").
     * 2. Single-digit values get padded with leading zeros (e.g. "2026-5-9" -> "2026-05-09").
     */

    private JTextField createFormattedField(String hint, int fieldType) {
        JTextField field = new JTextField(hint);
        field.setFont(FIELD_FONT);
        field.setForeground(Color.GRAY);
        field.setMaximumSize(new Dimension(COLUMN_WIDTH, 38));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        field.addFocusListener(new java.awt.event.FocusListener() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(hint)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            public void focusLost(java.awt.event.FocusEvent e) {
                String text = field.getText().trim();
                if (text.isEmpty()) {
                    field.setText(hint);
                    field.setForeground(Color.GRAY);
                } else {
                    String formatted = autoFormatField(text, fieldType);
                    field.setText(formatted);
                }
            }
        });

        return field;
    }


    private String autoFormatField(String text, int fieldType) {
        if (isAllDigits(text)) {
            text = insertSeparators(text, fieldType);
        }

        char separator = (fieldType == TYPE_DATE) ? '-' : ':';
        return padWithZeros(text, separator, fieldType);
    }

    /**
     * Returns true if the string contains only digit characters.
     */

    private boolean isAllDigits(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Inserts separators into a pure-digit string.
     * For dates: splits as YYYY-MM-DD if length is 6 to 8
     * For times: splits as HH:MM if length is 3 to 4
     */

    private String insertSeparators(String digits, int fieldType) {
        if (fieldType == TYPE_DATE) {
            int len = digits.length();
            if (len == 8) {
                return digits.substring(0, 4) + "-" + digits.substring(4, 6) + "-" + digits.substring(6, 8);
            } else if (len == 7) {
                return digits.substring(0, 4) + "-" + digits.substring(4, 5) + "-" + digits.substring(5, 7);
            } else if (len == 6) {
                return digits.substring(0, 4) + "-" + digits.substring(4, 5) + "-" + digits.substring(5, 6);
            }
            return digits;
        } else {
            int len = digits.length();
            if (len == 4) {
                return digits.substring(0, 2) + ":" + digits.substring(2, 4);
            } else if (len == 3) {
                return digits.substring(0, 1) + ":" + digits.substring(1, 3);
            } else if (len == 2) {
                return digits.substring(0, 1) + ":" + digits.substring(1, 2);
            }
            return digits;
        }
    }

    /**
     * Pads single-digit parts of a date or time string with leading zeros.
     * For dates, the year (first part) is left as-is.
     */

    private String padWithZeros(String text, char separator, int fieldType) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        String[] parts = text.split(java.util.regex.Pattern.quote(String.valueOf(separator)));
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();

            if (i == 0 && fieldType == TYPE_DATE) {
                result.append(part);
            } else if (part.length() == 1) {
                result.append("0").append(part);
            } else {
                result.append(part);
            }

            if (i < parts.length - 1) {
                result.append(separator);
            }
        }

        return result.toString();
    }

    /**
     * Returns the field's text, treating the hint placeholder as empty.
     */

    private String getCleanText(JTextField field, String hint) {
        String text = field.getText().trim();
        if (text.equals(hint)) {
            return "";
        }
        return text;
    }

    /**
     * Resets a field back to its hint state.
     */

    private void resetField(JTextField field, String hint) {
        field.setText(hint);
        field.setForeground(Color.GRAY);
    }

    /**
     * Called when the user clicks the "Add" button.
     * Reads the form values, parses the glucose level, creates a GlucoseEntry,
     * validates, and adds it to the diary if valid.
     */

    private void handleAddEntry() {
        String date = getCleanText(dateField, HINT_DATE);
        String time = getCleanText(timeField, HINT_TIME);
        String glucoseText = getCleanText(glucoseField, HINT_GLUCOSE);
        String notes = getCleanText(notesField, HINT_NOTES);

        // Check 1: Checks for empty required fields

        if (date.isEmpty() || time.isEmpty() || glucoseText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in Date, Time, and Glucose level.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check 2: Creates entry with glucose=0 temporarily, so date/time pass validation

        GlucoseEntry tempEntry = new GlucoseEntry(date, time, 1.0, notes);

        try {
            tempEntry.validate();
        } catch (InvalidEntryException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Invalid Entry",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check 3: Glucose level

        double glucoseLevel;
        try {
            glucoseLevel = Double.parseDouble(glucoseText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Glucose level must be a number.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        GlucoseEntry entry = new GlucoseEntry(date, time, glucoseLevel, notes);

        try {
            entry.validate();
        } catch (InvalidEntryException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Invalid Entry",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // All checks passed, data can be added to table

        diary.addEntry(entry);
        tableView.setEntries(diary.getAllEntries());
        graphView.setEntries(diary.getAllEntries());

        // Resets fields

        resetField(dateField, HINT_DATE);
        resetField(timeField, HINT_TIME);
        resetField(glucoseField, HINT_GLUCOSE);
        resetField(notesField, HINT_NOTES);
    }
}