package Swing;

import Swing.Accounts.Account;
import Swing.Accounts.Role;
import Swing.Validation.InvalidInputException;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.JPasswordField;

class AuthScreen {
    private final App app;
    private final JTextField loginUser;
    private final JPasswordField loginPass;
    private final JTextField signUpUser;
    private final JPasswordField signUpPass;
    private Role role = Role.SUPPLIER;

    //Connects the role, log in and sign up buttons.
    AuthScreen(App app) {
        this.app = app;
        loginUser = app.LogUsernameBtn;
        loginPass = app.LogPasswordBtn;
        signUpUser = app.CAUsernameTF;
        signUpPass = app.CAPasswordTF;
        app.SignUpBtn.setText("Create an account");
        app.SelectSupplier.addActionListener(e -> chooseRole(Role.SUPPLIER));
        app.SelectRecipient.addActionListener(e -> chooseRole(Role.RECIPIENT));
        app.LogInBtn.addActionListener(e -> app.dialogs.guard(this::logIn));
        app.SignUpBtn.addActionListener(e -> showSignUp());
        app.createAccBtn.addActionListener(e -> app.dialogs.guard(this::signUp));
    }

    // Remembers the chosen role and opens the log in window.
    private void chooseRole(Role chosen) {
        role = chosen;
        showLogin();
    }

    //Clears the log in fields and shows the log in window.
    private void showLogin() {
        clearLogin();
        app.nav.go(app.loginWindow, role.label() + " Log In");
    }

    // Clears the sign up fields and opens the sign up window.
    private void showSignUp() {
        clearSignUp();
        app.nav.go(app.createAccountWindow, role.label() + " Sign Up");
    }

    // Empties the log in fields.
    private void clearLogin() {
        loginUser.setText("");
        loginPass.setText("");
    }

    // Empties the sign up fields.
    private void clearSignUp() {
        signUpUser.setText("");
        signUpPass.setText("");
    }

    // Logs in and opens the establishment window.

    // Logs in and checks whether the account already has an establishment.
    private void logIn() throws InvalidInputException {
        Account account = app.accounts.logIn(
                role,
                loginUser.getText(),
                new String(loginPass.getPassword())
        );

        clearLogin();
        openEstablishment(account);
    }

    // Checks the saved establishment before deciding which screen to show.
    private void openEstablishment(Account account) {

        // No establishment yet: show the selection screen.
        if (account.getEstablishment() == null
                || account.getEstablishment().isBlank()) {

            if (account.getRole() == Role.SUPPLIER) {
                app.nav.go(app.supplierWindow,
                        "Supplier - " + account.getUsername());
            } else {
                app.nav.go(app.recipientWindow,
                        "Recipient - " + account.getUsername());
            }

            return;
        }

        // Establishment already exists: load it and skip selection.
        if (account.getRole() == Role.SUPPLIER) {
            app.supplierScreen.openSavedEstablishment();
        } else {
            app.recipientScreen.openSavedEstablishment();
        }
    }


    //Creates an account and returns to log in.
    private void signUp() throws InvalidInputException {
        app.accounts.register(role, signUpUser.getText(), new String(signUpPass.getPassword()));
        app.dialogs.info("Account Created", "Your " + role.label() + " account is ready. You can log in now.");
        clearSignUp();
        app.nav.back();
    }
}
