package Swing.Accounts;

public class Supplier extends Account {
    /** Creates a supplier account. */
    public Supplier(String username, String passwordHash, String establishment) {
        super(username, passwordHash, establishment);
    }

    /** Returns Role.SUPPLIER. */
    @Override
    public Role getRole() { return Role.SUPPLIER; }
}
