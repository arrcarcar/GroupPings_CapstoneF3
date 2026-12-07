package Swing;

import Swing.Foods.FoodItem;
import Swing.Validation.InvalidInputException;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.ArrayList;
// [PATTERN: Adapter - Structural] Adapts a List<FoodItem> (adaptee) to the TableModel interface (target) that JTable expects.
public class FoodTableModel extends AbstractTableModel {
    private record Column(String name, Function<FoodItem, Object> value) {
    }

    private static final Column ID = new Column("ID", FoodItem::getBatchId);
    private static final Column FOOD = new Column("Food", FoodItem::getName);
    private static final Column QTY = new Column("Qty", FoodItem::getQuantity);
    private static final Column TYPE = new Column("Type", FoodItem::getTypeName);
    private static final Column HOURS = new Column("Hrs left", FoodItem::getHoursLeft);
    private static final Column DONOR = new Column("Donor", FoodItem::getDonorName);
    private static final Column RECIPIENT = new Column("Recipient", FoodItem::getClaimedBy);
    private static final Column VOLUNTEER = new Column("Volunteer", FoodItem::getVolunteer);
    private static final Column STATUS = new Column("Status", FoodItem::getStatus);

    private final List<Column> columns;
    private final boolean withTake;
    private List<FoodItem> items = List.of();
    private int[] take = new int[0];

    // Creates a model with the given columns.
    private FoodTableModel(boolean withTake, Column... columns) {
        this.withTake = withTake;
        this.columns = List.of(columns);
    }

    //Model for the dispatch feed.
    public static FoodTableModel feed() {
        return new FoodTableModel(false, ID, FOOD, QTY, TYPE, HOURS, DONOR);
    }

    // Model for active deliveries.
    public static FoodTableModel active() {
        return new FoodTableModel(false, ID, FOOD, QTY, RECIPIENT, VOLUNTEER, STATUS);
    }
    public static FoodTableModel receive(){
        return new FoodTableModel(false, ID, FOOD, QTY, DONOR, VOLUNTEER, STATUS);
    }
    // Model for recipient delivery tracking.

    // Model for the recipient pick-up table, with a Take column.
    public static FoodTableModel pickup() {
        return new FoodTableModel(true, ID, FOOD, QTY, TYPE, HOURS, DONOR);
    }

    // Attaches this model to a JTable and sets column widths.
    public void bindTo(JTable table, int... widths) {
        table.setModel(this);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // Replaces the shown items and resets the Take quantities.
    public void setItems(List<FoodItem> newItems) {
        items = List.copyOf(newItems);
        take = new int[items.size()];
        fireTableDataChanged();
    }

    // Returns the item in the selected row or throws.
    public FoodItem selected(JTable table) throws InvalidInputException {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new InvalidInputException("Select a row in the table first.");
        }
        return items.get(table.convertRowIndexToModel(row));
    }
    // Returns all selected deliveries.
    public List<FoodItem> selectedItems(JTable table)
            throws InvalidInputException {

        int[] rows = table.getSelectedRows();

        if (rows.length == 0) {
            throw new InvalidInputException(
                    "Select at least one delivery."
            );
        }

        List<FoodItem> selected = new ArrayList<>();

        for (int row : rows) {
            selected.add(
                    items.get(table.convertRowIndexToModel(row))
            );
        }

        return selected;
    }


    public Map<String, Integer> picks() {
        Map<String, Integer> picks = new LinkedHashMap<>();
        for (int row = 0; row < items.size(); row++) {
            if (take[row] > 0) {
                picks.put(items.get(row).getBatchId(), take[row]);
            }
        }
        return picks;
    }

    // Returns the number of items.
    @Override
    public int getRowCount() {
        return items.size();
    }

    //Returns the number of columns, including Take when used.
    @Override
    public int getColumnCount() {
        return columns.size() + (withTake ? 1 : 0);
    }

    // Returns a column title.
    @Override
    public String getColumnName(int col) {
        return col < columns.size() ? columns.get(col).name() : "Take";
    }

    // Returns Integer for the Take column.
    @Override
    public Class<?> getColumnClass(int col) {
        return col < columns.size() ? Object.class : Integer.class;
    }

    // Only the Take column can be edited.
    @Override
    public boolean isCellEditable(int row, int col) {
        return col >= columns.size();
    }

    // Returns the cell value from the item or the Take array.
    @Override
    public Object getValueAt(int row, int col) {
        return col < columns.size() ? columns.get(col).value().apply(items.get(row)) : take[row];
    }

    // Stores a typed Take quantity.
    @Override
    public void setValueAt(Object value, int row, int col) {
        take[row] = (Integer) value;
        fireTableCellUpdated(row, col);
    }
}
