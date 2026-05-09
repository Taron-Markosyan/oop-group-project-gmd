package am.aua.glucosediary;

import java.util.ArrayList;

public class DiaryManager {
    // instance variables
    private ArrayList<GlucoseEntry> entries = new ArrayList<>();

    // accessors
    public int getEntryCount() { return entries.size(); }

    public ArrayList<GlucoseEntry> getAllEntries() {
        return new ArrayList<>(entries);
    }

    // mutators
    public void setAllEntries(ArrayList<GlucoseEntry> entries) {
        this.entries = new ArrayList<>(entries);
    }

    private boolean doesEntryExist(GlucoseEntry entry) {
        return entries.contains(entry);
    }

    public void addEntry(GlucoseEntry entry) {
        entries.add(entry);
    }

    public void addEntry(GlucoseEntry entry, int index) {
        entries.add(index, entry);
    }

    public void deleteEntry(GlucoseEntry entry) {
        entries.remove(entry);
    }

    public void editEntry(int id, GlucoseEntry newEntry) {
        entries.set(id, newEntry);
    }
}
