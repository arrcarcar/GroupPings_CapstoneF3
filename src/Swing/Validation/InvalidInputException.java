package Swing.Validation;

public class InvalidInputException extends Exception {
    /** Creates an input error with a user-friendly message. */
    public InvalidInputException(String message) {
        super(message);
    }
}
