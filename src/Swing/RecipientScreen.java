package Swing;

import Swing.Dispatch.DispatchStrategy;
import Swing.Validation.InvalidInputException;
import Swing.Foods.FoodItem;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import java.util.Map;
import java.util.List;

class RecipientScreen {
    private final App app;
    private final FoodTableModel urgency = FoodTableModel.pickup();
    private final FoodTableModel volume = FoodTableModel.pickup();
    private final FoodTableModel receive = FoodTableModel.receive();
    private final PanelManager tables = new PanelManager();

    // Builds the recipient pick-up behaviour.
    RecipientScreen(App app) {
        this.app = app;
        setUpTable(app.urgencyTable, urgency);
        setUpTable(app.volumeTable, volume);
        receive.bindTo(app.supplierDeliveryTable, 50, 150, 50, 150, 100);
        app.supplierDeliveryTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tables.add(app.urgencyTablePanel, app.volumeTablePanel);
        bindListeners();

    }

    // Connects the dropdown and buttons.
    private void bindListeners() {
        app.recipientTableCB.setModel(new DefaultComboBoxModel<>(DispatchStrategy.NAMES));
        app.recipientTableCB.addActionListener(e -> showTable());
        app.recipientConfirm.addActionListener(e -> open());
        app.ClaimButton.addActionListener(e -> app.dialogs.guard(this::claim));
        app.btnAssign.addActionListener(e -> app.dialogs.guard(this::assign));
        app.btnDelivered.addActionListener(e -> app.dialogs.guard(this::deliver));
        app.logOutRecipientbtn.addActionListener(e -> app.nav.home());
    }

    // Binds a table to its model and adds the Take spinner column.
    private void setUpTable(JTable table, FoodTableModel model) {
        model.bindTo(table, 50, 150, 50, 110, 70, 170, 80);
        SpinnerEditor spinner = new SpinnerEditor(2);
        table.getColumnModel().getColumn(6).setCellRenderer(spinner);
        table.getColumnModel().getColumn(6).setCellEditor(spinner);
        table.setRowHeight(26);
    }


    // Saves the newly selected establishment, then opens the pick-up screen.
    private void open() {
        app.accounts.setEstablishment(
                (String) app.recipientCB.getSelectedItem()
        );

        showRecipientScreen();
    }

    // Loads the saved establishment without saving it again.
    void openSavedEstablishment() {
        app.recipientCB.setSelectedItem(
                app.accounts.current().getEstablishment()
        );

        showRecipientScreen();
    }

    // Common pick-up screen opening process.
    private void showRecipientScreen() {
        refresh();
        showTable();

        app.nav.go(
                app.mainRecipientWindow,
                "Pick Up - " + app.accounts.current().getDisplayName()
        );
    }


    //Shows the urgency or volume table.
    private void showTable() {
        tables.show(app.recipientTableCB.getSelectedIndex() == 0 ? app.urgencyTablePanel : app.volumeTablePanel);
    }

    //Reloads both pick-up tables.
    private void refresh() {
        urgency.setItems(app.dispatch.available(DispatchStrategy.of(0)));
        volume.setItems(app.dispatch.available(DispatchStrategy.of(1)));
        receive.setItems(
                app.dispatch.recipientDeliveries(
                        app.accounts.current().getUsername()
                )
        );
    }

    // Claims every item with a Take quantity above zero.
    private void claim() throws InvalidInputException {
        boolean byUrgency = app.recipientTableCB.getSelectedIndex() == 0;
        stopEditing(byUrgency ? app.urgencyTable : app.volumeTable);
        Map<String, Integer> picks = (byUrgency ? urgency : volume).picks();
        if (picks.isEmpty()) {
            throw new InvalidInputException("Set a quantity above 0 for at least one item in the Take column.");
        }
        try {
            claimAll(picks);
            app.dialogs.info("Claim Confirmed", "You claimed " + picks.size() + " item(s). A volunteer will deliver them.");
        } finally {
            refresh();
        }
    }

    // Commits a spinner that is still being edited.
    private void stopEditing(JTable table) {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
    }

    // Claims each picked batch for the logged-in recipient.
    private void claimAll(Map<String, Integer> picks) throws InvalidInputException {
        for (Map.Entry<String, Integer> pick : picks.entrySet()) {
            app.dispatch.claim(pick.getKey(), app.accounts.current().getUsername(), pick.getValue());
        }
    }


    //Assigns the same volunteer to all selected deliveries.
    private void assign() throws InvalidInputException {

        List<FoodItem> selected =
                receive.selectedItems(app.supplierDeliveryTable);

        String volunteer = app.txtVolunteer.getText();
        String recipient = app.accounts.current().getUsername();

        if (volunteer.trim().isEmpty()) {
            throw new InvalidInputException(
                    "Enter a volunteer name first."
            );
        }

        int skipped = 0;

        for (FoodItem item : selected) {
            try {
                app.dispatch.assignVolunteer(
                        item.getBatchId(),
                        volunteer,
                        recipient
                );
            } catch (InvalidInputException e) {
                skipped++;
            }
        }

        if (skipped == 0) {
            app.txtVolunteer.setText("");
        }
        refresh();

        if (skipped > 0) {
            throw new InvalidInputException(
                    skipped + " selected row(s) were skipped.\nA volunteer can only be assigned to REQUEST batches."
            );
        }
    }




    // Marks all selected deliveries as delivered.
    private void deliver() throws InvalidInputException {

        List<FoodItem> selected =
                receive.selectedItems(app.supplierDeliveryTable);

        String recipient = app.accounts.current().getUsername();

        int skipped = 0;
        for (FoodItem item : selected) {
            try {
                app.dispatch.markDelivered(
                        item.getBatchId(),
                        recipient
                );
            } catch (InvalidInputException e) {
                skipped++;
            }
        }

        refresh();

        if (skipped > 0) {
            throw new InvalidInputException(
                    skipped + " selected row(s) were skipped.\nOnly PICKED UP batches can be marked as delivered."
            );
        }
    }
}
