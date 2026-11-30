package Swing.Accounts;

public enum Role {
    SUPPLIER("Supplier"),
    RECIPIENT("Recipient");

    private final String label;

    /** Stores the display label. */
    Role(String label) {
        this.label = label;
    }

    /** Returns the display label. */
    public String label() {
        return label;
    }
}
