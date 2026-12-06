package Swing;

import Swing.Accounts.AccountManager;
import Swing.Dispatch.DispatchManager;
import Swing.FileHandling.StorageException;

import javax.swing.*;
import java.util.List;

//Main window and composition root: creates the managers and screens.
public class App extends JFrame {
    static final String APP_TITLE = "DonatEAT";

    final AccountManager accounts = new AccountManager();
    final DispatchManager dispatch = new DispatchManager();
    final DialogManager dialogs = new DialogManager(this);
    NavigationManager nav;
    SupplierScreen supplierScreen;
    RecipientScreen recipientScreen;

    JPanel pnlMain, selectWindow, loginWindow, createAccountWindow, supplierWindow, recipientWindow;
    JPanel dashboardWindow, mainRecipientWindow, urgencyTablePanel, volumeTablePanel;
    JButton SelectSupplier, SelectRecipient, LogInBtn, SignUpBtn, createAccBtn;
    JButton supplierConfirm, supplierBack, recipientConfirm, recipientBack, ClaimButton;
    JButton btnBackToMenu, btnAddSurplus, btnClaim, btnAssign, btnDelivered;
    JTextField LogUsernameBtn, CAUsernameTF;
    JPasswordField LogPasswordBtn, CAPasswordTF;
    JTextField txtFoodName, txtQuantity, txtExpiry, txtVolunteer;
    JComboBox<String> supplierCB, recipientCB, recipientTableCB, foodTypeCB, strategyCB;
    JTable urgencyTable, volumeTable, feedTable, activeTable;
    JTabbedPane dashboardTabs;
    JCheckBox chkFlag;
    JLabel lblExpiry;
    JTabbedPane tabbedPane1;
    JTable supplierDeliveryTable;
    JButton btnPickUp;
    JButton logOutRecipientbtn;

    //Builds the window, registers the panels and creates the three screens.
    App() {
        setContentPane(pnlMain);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        nav = new NavigationManager(this, pnlMain, APP_TITLE, selectWindow, accounts::logOut);
        setJMenuBar(nav.menuBar());
        nav.register(selectWindow, loginWindow, createAccountWindow, supplierWindow, recipientWindow,
                dashboardWindow, mainRecipientWindow);
        nav.markPublic(selectWindow, loginWindow, createAccountWindow);
        nav.markWide(dashboardWindow, mainRecipientWindow);
        supplierScreen = new SupplierScreen(this);
        recipientScreen = new RecipientScreen(this);
        new AuthScreen(this);
        wireBackButtons();
        nav.home();
        setVisible(true);
        reportSkippedRecords();
    }

    // Makes every Back button log out and return to the welcome screen.
    private void wireBackButtons() {
        for (JButton back : List.of(supplierBack, recipientBack)) {
            back.addActionListener(e -> nav.back());
        }
        btnBackToMenu.addActionListener(e -> nav.home());
    }

    // Warns the user if any data lines could not be loaded.
    private void reportSkippedRecords() {
        int skipped = accounts.skippedRecords() + dispatch.skippedRecords();
        if (skipped > 0) {
            dialogs.warn("Data Warning", skipped + " unreadable line(s) were skipped while loading.\n"
                    + "A backup copy (.bak) of each affected file was saved in the data folder.");
        }
    }

    // Starts the app on the Swing thread; shows a dialog if the data files cannot be read.
    public static void main(String[] args) {
        System.setProperty("swing.defaultlaf", UIManager.getSystemLookAndFeelClassName());
        SwingUtilities.invokeLater(() -> {
            try {
                new App();
            } catch (StorageException e) {
                new DialogManager(null).error("Storage Error", e.getMessage());
                System.exit(1);
            }
        });
    }
}
