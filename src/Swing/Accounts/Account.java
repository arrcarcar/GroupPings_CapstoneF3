package Swing.Accounts;

import Swing.FileHandling.CsvRecord;

public abstract class Account implements CsvRecord {
    private final String username;
    private final String passwordHash;
    private String establishment;

    protected Account(String username, String passwordHash, String establishment) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.establishment = establishment == null ? "" : establishment;
    }

    // Returns this account's role.
    public abstract Role getRole();

    // Returns the username plus establishment for display.
    public String getDisplayName() {
        return establishment.isBlank()
                ? username
                : username + " (" + establishment + ")";
    }

    // Returns this account as one line of accounts.txt.
    @Override
    public String toCsv() {
        return String.join(",", getRole().name(), username, passwordHash, establishment);
    }

    // Returns the username.
    public String getUsername() { return username; }
    // Returns the stored password hash.
    public String getPasswordHash() { return passwordHash; }
    // Returns the saved establishment.
    public String getEstablishment() { return establishment; }
    // Sets the establishment.
    public void setEstablishment(String establishment) {
        this.establishment = establishment == null ? "" : establishment;
    }
}
