package Swing.Accounts;

// Factory Method - Creational because it chooses which Account subclass to build, so no other class calls new Supplier/Recipient.
public final class AccountFactory {
    public static final int FIELDS = 4;

    // Private constructor: this class is only used statically.
    private AccountFactory() {
    }

    // Builds a brand-new account from a role and an already hashed password.
    public static Account create(Role role, String username, String passwordHash) {
        return build(role, username, passwordHash, "");
    }

    // Rebuilds an account from one row of accounts.txt.
    public static Account fromCsv(String[] f) {
        return build(Role.valueOf(f[0]), f[1], f[2], f[3]);
    }

    // The single place where the Account subclass is chosen.
    private static Account build(Role role, String username, String passwordHash, String establishment) {
        return switch (role) {
            case SUPPLIER -> new Supplier(username, passwordHash, establishment);
            case RECIPIENT -> new Recipient(username, passwordHash, establishment);
        };
    }
}
