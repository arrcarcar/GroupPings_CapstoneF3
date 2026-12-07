package Swing;

import Swing.Dispatch.DispatchStrategy;
import Swing.Validation.InvalidInputException;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JTextField;
import java.util.List;
import javax.swing.ListSelectionModel;
import Swing.Foods.FoodItem;


class SupplierScreen {
    private final App app;
    private final FoodTableModel feed = FoodTableModel.feed();
    private final FoodTableModel active = FoodTableModel.active();
    private final FoodTableModel receive = FoodTableModel.receive();

    // Builds the supplier dashboard behaviour.
    SupplierScreen(App app) {
        this.app = app;
        bindTables();
        bindDropdowns();
        bindButtons();
        updateLabels();
    }

    //Attaches the feed and active tables to their models.
    private void bindTables() {
        feed.bindTo(app.feedTable, 50, 150, 50, 110, 70, 170);
        active.bindTo(app.activeTable, 50, 150, 50, 170, 120, 90);
        app.activeTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    }

    // Fills the food type and strategy dropdowns.
    private void bindDropdowns() {
        app.foodTypeCB.setModel(new DefaultComboBoxModel<>(new String[]{"Perishable", "Non-perishable"}));
        app.strategyCB.setModel(new DefaultComboBoxModel<>(DispatchStrategy.NAMES));
        app.foodTypeCB.addActionListener(e -> updateLabels());
        app.strategyCB.addActionListener(e -> {
            app.dispatch.setStrategy(DispatchStrategy.of(app.strategyCB.getSelectedIndex()));
            refresh();
        });
    }

    // Connects the dashboard buttons to their actions.
    private void bindButtons() {
        app.supplierConfirm.addActionListener(e -> open());
        app.btnAddSurplus.addActionListener(e -> app.dialogs.guard(this::addSurplus));
        app.btnClaim.setVisible(false);
        app.btnPickUp.addActionListener(e -> app.dialogs.guard(this::pickUp));
    }


    // Saves the newly selected establishment, then opens the dashboard.
    private void open() {
        app.accounts.setEstablishment(
                (String) app.supplierCB.getSelectedItem()
        );

        showDashboard();
    }

    // Loads the saved establishment without saving it again.
    void openSavedEstablishment() {
        app.supplierCB.setSelectedItem(
                app.accounts.current().getEstablishment()
        );

        showDashboard();
    }

    // Common dashboard opening process.
    private void showDashboard() {
        clearForm();
        app.txtVolunteer.setText("");
        app.dashboardTabs.setSelectedIndex(0);
        refresh();

        app.nav.go(
                app.dashboardWindow,
                "Dashboard - " + app.accounts.current().getDisplayName()
        );
    }


    // Adds the food typed in the Donor Portal form.
    private void addSurplus() throws InvalidInputException {
        app.dispatch.addFoodItem(isPerishable(), app.txtFoodName.getText(), app.txtQuantity.getText(),
                app.txtExpiry.getText(), app.chkFlag.isSelected(), app.accounts.current().getDisplayName());
        app.dialogs.info("Success", "Surplus added to the dispatch feed.");
        clearForm();
        refresh();
    }


    // Marks every ON ROUTE row as picked up; other selected rows are skipped and reported.
    private void pickUp() throws InvalidInputException {

        List<FoodItem> selected = active.selectedItems(app.activeTable);

        String username = app.accounts.current().getUsername();

        int skipped = 0;

        for (FoodItem item : selected) {
            try {
                app.dispatch.markPickedUp(
                        item.getBatchId(),
                        username
                );
            } catch (InvalidInputException e) {
                skipped++;
            }
        }

        refresh();

        if (skipped > 0) {
            throw new InvalidInputException(
                    skipped + " selected row(s) were skipped.\nOnly ON ROUTE deliveries can be marked as picked up."
            );
        }
    }


    // Reloads both dashboard tables.
    private void refresh() {
        String username = app.accounts.current().getUsername();

        feed.setItems(
                app.dispatch.availableForSupplier(username)
        );

        active.setItems(
                app.dispatch.activeDeliveriesForSupplier(username)
        );
    }

    //Tells whether Perishable is selected.
    private boolean isPerishable() {
        return app.foodTypeCB.getSelectedIndex() == 0;
    }

    // Changes the form labels to match the food type.
    private void updateLabels() {
        boolean perishable = isPerishable();
        app.lblExpiry.setText(perishable ? "Hours until expiration" : "Days until best-before");
        app.chkFlag.setText(perishable ? "Requires refrigeration" : "Packaging intact");
        app.chkFlag.setSelected(!perishable);
    }

    // Resets the Donor Portal form.
    private void clearForm() {
        app.foodTypeCB.setSelectedIndex(0);
        for (JTextField field : List.of(app.txtFoodName, app.txtQuantity, app.txtExpiry)) {
            field.setText("");
        }
        updateLabels();
    }
}
