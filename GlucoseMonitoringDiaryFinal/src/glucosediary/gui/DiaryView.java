package glucosediary.gui;

import glucosediary.core.GlucoseEntry;
import javax.swing.*;
import java.util.ArrayList;

/**
 * Abstract parent class for any view that displays diary entries.
 * Both TableView and GraphView extend this class.
 */

public abstract class DiaryView extends JPanel {
    protected ArrayList<GlucoseEntry> entries = new ArrayList<>();

    /**
     * Updates this view with new entries and claims a refresh.
     */

    public void setEntries(ArrayList<GlucoseEntry> newEntries) {
        this.entries = newEntries;
        refreshView();
    }

    /**
     * Each view must define how to redraw itself.
     * TableView rebuilds the table and GraphView triggers repaint().
     */

    public abstract void refreshView();
}