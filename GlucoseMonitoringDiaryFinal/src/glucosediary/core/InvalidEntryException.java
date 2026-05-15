package glucosediary.core;

/**
 * Custom exception thrown when a GlucoseEntry has invalid data.
 * Carries a specific message describing which field is invalid
 * so the UI can display a helpful error to the user.
 */

public class InvalidEntryException extends Exception {
    public InvalidEntryException(String message) {
        super(message);
    }
}