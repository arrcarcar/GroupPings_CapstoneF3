package Swing.Accounts;

public class Recipient extends Account {
    /** Creates a recipient account. */
    public Recipient(String username, String passwordHash, String establishment) {
        super(username, passwordHash, establishment);
    }

    /** Returns Role.RECIPIENT. */
    @Override
    public Role getRole() { return Role.RECIPIENT; }
}
