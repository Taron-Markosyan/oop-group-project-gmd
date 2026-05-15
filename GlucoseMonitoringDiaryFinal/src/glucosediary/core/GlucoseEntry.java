package glucosediary.core;

/**
 * Represents a single glucose reading logged by the user
 * Stores the date, time, glucose level (mmol/L) and optional notes
 * for each entry in the diary
 */

public class GlucoseEntry {
    // Instance variables

    private static int nextID = 1;
    private int id;
    private String date;
    private String time;
    private double glucoseLevel;
    private String notes;

    // Constructors

    /**
     * Creates a new glucose entry with the given values.
     */

    public GlucoseEntry (String date, String time, double glucoseLevel, String notes) {
        this.id = nextID;
        nextID++;
        this.date = date;
        this.time = time;
        this.glucoseLevel = glucoseLevel;
        this.notes = notes;
    }

    /**
     * A copy constructor which creates a duplicate of an existing entry
     */

    public GlucoseEntry (GlucoseEntry e) {
        this.id = e.id;
        this.date = e.date;
        this.time = e.time;
        this.glucoseLevel = e.glucoseLevel;
        this.notes = e.notes;
    }

    // Accessors (getters)

    public int getID () { return id; }
    public String getDate () { return date; }
    public String getTime () { return time; }
    public double getGlucoseLevel () { return glucoseLevel; }
    public String getNotes () { return notes; }

    // Mutators (setters)

    public void setDate (String date) { this.date = date; }
    public void setTime (String time) { this.time = time; }
    public void setGlucoseLevel (double glucoseLevel) { this.glucoseLevel = glucoseLevel; }
    public void setNotes (String notes) { this.notes = notes; }

    // Status method connected to enum

    /**
     * Returns the medical status (LOW, NORMAL, HIGH) of this entry's glucose level.
     */

    public GlucoseLevel getStatus () {
        if (this.glucoseLevel < 3.9)
            return GlucoseLevel.LOW;
        if (this.glucoseLevel > 7.8)
            return GlucoseLevel.HIGH;
        return GlucoseLevel.NORMAL;
    }

    // Validation of entries

    /**
     * Validates this entry's data. Throws InvalidEntryException with a
     * specific message if any field is incorrect.
     */

    public void validate () throws InvalidEntryException {
        // Check date is not null and matches YYYY-MM-DD format
        if (date == null || !isValidDateFormat(date)) {
            throw new InvalidEntryException("Invalid date. Expected format: YYYY-MM-DD");
        }

        // Check time is not null and matches HH:MM format
        if (time == null || !isValidTimeFormat(time)) {
            throw new InvalidEntryException("Invalid time. Expected format: HH:MM (24-hour)");
        }

        // Check glucose level is in a given range
        if (glucoseLevel <= 0 || glucoseLevel > 30) {
            throw new InvalidEntryException("Glucose level must be between 0 and 30 mmol/L");
        }
    }

    /**
     * Checks whether a string matches the date format YYYY-MM-DD
     * and has valid month (01-12) and day (01-31) ranges.
     */

    private boolean isValidDateFormat (String s) {
        // Length must be exactly 10 characters
        if (s.length() != 10) return false;

        // Dashes must be in positions 4 and 7
        if (s.charAt(4) != '-' || s.charAt(7) != '-') return false;

        // Try to extract and parse year, month, day

        try {
            int year = Integer.parseInt(s.substring(0, 4));
            int month = Integer.parseInt(s.substring(5, 7));
            int day = Integer.parseInt(s.substring(8, 10));

            if (year < 1900 || year > 2100) return false;
            if (month < 1 || month > 12) return false;
            if (day < 1 || day > 31) return false;

            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks whether a string matches the time format HH:MM
     * and has valid hour (00-23) and minute (00-59) ranges.
     */

    private boolean isValidTimeFormat (String s) {
        // Length must be exactly 5 characters
        if (s.length() != 5)

        // Colon must be in position 2
        if (s.charAt(2) != ':') return false;

        try {
            int hour = Integer.parseInt(s.substring(0, 2));
            int minute = Integer.parseInt(s.substring(3, 5));

            if (hour < 0 || hour > 23) return false;
            if (minute < 0 || minute > 59) return false;

            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Two entries considered equal if they share same id, date, time and glucose level
     */

    public boolean equals (Object obj) {
        if (obj == null)
            return false;
        if (this.getClass() != obj.getClass())
            return false;

        GlucoseEntry e = (GlucoseEntry) obj;
        return this.id == e.id &&
                this.date.equals(e.date) &&
                this.time.equals(e.time) &&
                this.glucoseLevel == e.glucoseLevel;
    }

    /**
     * toString method to return user-friendly output
     */

    public String toString () {
        return "GlucoseEntry = {" + "id =  " + id + ", date = " + date +
                ", time = " + time + ", glucose level = " + glucoseLevel
                + ", notes = " + notes + "}";
    }
}