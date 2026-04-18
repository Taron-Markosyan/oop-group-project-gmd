package am.aua.glucosediary;

public class DiaryManager {
    // instance variables
    private GlucoseEntry[] entries = new GlucoseEntry[1000];
    private int entryCount = 0;

    // accessors
    public int getEntryCount() { return entryCount; }

    public GlucoseEntry[] getAllEntries() {
        GlucoseEntry[] allEntries = new GlucoseEntry[entryCount];
        for (int i = 0; i < entryCount; i++) {
            allEntries[i] = entries[i];
        }
        return allEntries;
    }

    // mutators
    public void setEntryCount(int entryCount) {
        if (entryCount >= 0 && entryCount <= 1000)
            this.entryCount = entryCount;
    }

    public void setAllEntries(GlucoseEntry[] entries) {
        setEntryCount(entries.length);
        for (int i = 0; i < entryCount; i++) {
            this.entries[i] = entries[i];
        }
    }

    private boolean doesEntryExist(GlucoseEntry entry) {
        if (entry == null) return false;
        for (int i = 0; i < entryCount; i++) {
            if (entries[i].equals(entry)) {
                return true;
            }
        }
        return false;
    }

    public void addEntry(GlucoseEntry entry) {
        if (entryCount >= entries.length) {
            System.out.println("Diary is full");
            return;
        }
        if (doesEntryExist(entry)) {
            System.out.println("Entry already exists");
        }
        else {
            entries[entryCount] = entry;
            entryCount++;
        }
    }

    public void deleteEntry(GlucoseEntry entry) {
        if (!doesEntryExist(entry))
            System.out.println("Entry does not exist");
        else {
            for (int i = 0; i < entryCount; i++) {
                if (entries[i].equals(entry)) {
                    for (int j = i; j < entryCount - 1; j++) {
                        entries[j] = entries[j + 1];
                    }
                    entries[entryCount - 1] = null;
                    entryCount--;
                    return;
                }
            }
        }
    }

    public void editEntry(int id, GlucoseEntry newEntry) {
        for (int i = 0; i < entryCount; i++) {
            if (entries[i].getID() == id) {
                entries[i] = new GlucoseEntry(newEntry);
                return;
            }
        }
    }
}
