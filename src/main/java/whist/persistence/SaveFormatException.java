package whist.persistence;

/** The file exists but is not a valid or supported whist save file. */
public class SaveFormatException extends Exception {
    public SaveFormatException(String message) { super(message); }
    public SaveFormatException(String message, Throwable cause) { super(message, cause); }
}
