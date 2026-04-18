package am.aua.glucosediary;

/**
 * Represents a single glucose reading logged by the user.
 * Stores the date, time, glucose level and optional notes
 * for each entry in the diary.
*/

public class GlucoseEntry {

	private int id;
	private String date;
	private String time;
	private double glucoseLevel;
	private String notes;

	public GlucoseEntry(int id, String date, String time, 
				double glucoseLevel, String notes) {
	
		this.id = id;
		this.date = date;
		this.time = time;
		this.glucoseLevel = glucoseLevel;
		this.notes = notes;
	}

	public int getID () {
		return id;
	}

	public String getDate () {
		return date;
	}

	public String getTime () {
		return time;
	}

	public double getGlucoseLevel () {
		return glucoseLevel;
	}

	public String getNotes () {
		return notes;
	}

	public void setDate (String date) {
		this.date = date;
	}

	public void setTime (String time) {
		this.time = time;
	}

	public void setGlucoseLevel (double glucoseLevel) {
		this.glucoseLevel = glucoseLevel;
	}

	public void setNotes (String notes) {
		this.notes = notes;
	}

	public boolean validate () {

		if (date == null)
			return false;

		if (time == null)
			return false;

		if (glucoseLevel <= 0) 
			return false;

		return true;
	}

	
	public String toString () {

		return "GlucoseEntry = {" + "id=" + id +", date=" + date + ", time=" + time +
               		", glucoseLevel=" + glucoseLevel + ", notes=" + notes + "}";

	}
}