package Swing.Accounts;

import Swing.FileHandling.RecordStore;
import Swing.Validation.InvalidInputException;
import Swing.Validation.ValidationManager;

// Facade - Structural, simple account operations for the GUI; hides RecordStore, file handling, hashing and validation.
public class AccountManager {
    private final ValidationManager validation = new ValidationManager();
    private final PasswordManager passwords = new PasswordManager();
    private final RecordStore<Account> store =
            new RecordStore<>("accounts.txt", AccountFactory.FIELDS, AccountFactory::fromCsv);
    private Account current;

    // Validates and saves a new account; rejects duplicate usernames.
    public void register(Role role, String username, String password) throws InvalidInputException {
        String name = validation.text("Username", username);
        validation.required("Password", password);
        if (find(name) != null) {
            throw new InvalidInputException("That username is already taken.");
        }
        store.all().add(AccountFactory.create(role, name, passwords.hash(password)));
        store.save();
    }

    // Checks the credentials and role, then remembers the logged-in account.
    public Account logIn(Role role, String username, String password) throws InvalidInputException {
        Account account = find(username.trim());
        if (account == null || !passwords.matches(password, account.getPasswordHash())) {
            throw new InvalidInputException("Wrong username or password.");
        }
        if (account.getRole() != role) {
            throw new InvalidInputException("That is a " + account.getRole().label()
                    + " account. Go back and choose " + account.getRole().label() + ".");
        }
        current = account;
        return account;
    }

    // Forgets the logged-in account.
    public void logOut() {
        current = null;
    }

    // Returns the logged-in account.
    public Account current() {
        return current;
    }

    // Saves the establishment chosen by the logged-in account.
    public void setEstablishment(String establishment) {
        current.setEstablishment(establishment);
        store.save();
    }

    // Returns how many unreadable lines were skipped while loading.
    public int skippedRecords() {
        return store.skipped();
    }

    // Finds an account by username, ignoring case.
    private Account find(String username) {
        return store.all().stream().filter(a -> a.getUsername().equalsIgnoreCase(username)).findFirst().orElse(null);
    }
}
