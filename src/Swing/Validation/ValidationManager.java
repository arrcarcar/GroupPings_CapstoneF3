package Swing.Validation;

/** Shared input checks reused by every manager. */
public class ValidationManager {
    /** Rejects null or empty values. */
    public String required(String label, String value) throws InvalidInputException {
        if (value == null || value.isEmpty()) {
            throw new InvalidInputException(label + " cannot be left blank!");
        }
        return value;
    }

    /** Returns trimmed text; rejects blank text and commas. */
    public String text(String label, String value) throws InvalidInputException {
        String text = required(label, value == null ? null : value.trim());
        if (text.contains(",")) {
            throw new InvalidInputException(label + " cannot contain commas!");
        }
        return text;
    }

    /** Returns a whole number above zero or throws. */
    public int positiveInt(String label, String value) throws InvalidInputException {
        int number;
        try {
            number = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(label + " must be a whole number!");
        }
        if (number <= 0) {
            throw new InvalidInputException(label + " must be greater than zero!");
        }
        return number;
    }
}
