package Swing;

import Swing.FileHandling.StorageException;
import Swing.Validation.InvalidInputException;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Shows all JOptionPane dialogs and turns exceptions into user messages. */
public class DialogManager {
    @FunctionalInterface
    public interface Action {
        void run() throws InvalidInputException;
    }

    private final Component parent;

    /** Remembers the window dialogs belong to. */
    public DialogManager(Component parent) {
        this.parent = parent;
    }

    /** Shows an information dialog. */
    public void info(String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Shows a warning dialog. */
    public void warn(String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    /** Shows an error dialog. */
    public void error(String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    /** Runs an action and shows a dialog if it fails. */
    public void guard(Action action) {
        try {
            action.run();
        } catch (InvalidInputException e) {
            error("Invalid Input", e.getMessage());
        } catch (StorageException e) {
            error("Storage Error", e.getMessage());
        }
    }
}
