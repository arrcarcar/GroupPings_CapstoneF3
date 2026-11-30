package Swing.Foods;

import Swing.FileHandling.CsvRecord;

public abstract class FoodItem implements CsvRecord {
    public static final String AVAILABLE = "AVAILABLE";
    public static final String CLAIMED = "CLAIMED";
    public static final String ON_ROUTE = "ON ROUTE";
    public static final String DELIVERED = "DELIVERED";

    private final String batchId;
    private final String name;
    private final String donorName;
    private int quantity;
    private String status = AVAILABLE;
    private String claimedBy = "-";
    private String volunteer = "-";

    /** Sets the fields every batch has. */
    protected FoodItem(String batchId, String name, int quantity, String donorName) {
        this.batchId = batchId;
        this.name = name;
        this.quantity = quantity;
        this.donorName = donorName;
    }

    /** Tells whether the batch may be given out. */
    public abstract boolean isSafeForDistribution();

    /** Returns hours before the food expires. */
    public abstract int getHoursLeft();

    /** Returns the food type name. */
    public abstract String getTypeName();

    /** Returns a copy with a new id and quantity. */
    public abstract FoodItem copyWith(String newId, int newQuantity);

    /** Returns the type-specific CSV fields. */
    protected abstract String extraCsv();

    /** Returns this batch as one line of inventory.txt. */
    @Override
    public String toCsv() {
        return String.join(",", getTypeName(), batchId, name, String.valueOf(quantity),
                donorName, extraCsv(), status, claimedBy, volunteer);
    }

    /** Returns the batch id. */
    public String getBatchId() { return batchId; }
    /** Returns the food name. */
    public String getName() { return name; }
    /** Returns the donor name. */
    public String getDonorName() { return donorName; }
    /** Returns the quantity. */
    public int getQuantity() { return quantity; }
    /** Returns the status. */
    public String getStatus() { return status; }
    /** Returns who claimed it. */
    public String getClaimedBy() { return claimedBy; }
    /** Returns the assigned volunteer. */
    public String getVolunteer() { return volunteer; }
    /** Sets the quantity. */
    public void setQuantity(int quantity) { this.quantity = quantity; }
    /** Sets the status. */
    public void setStatus(String status) { this.status = status; }
    /** Sets who claimed it. */
    public void setClaimedBy(String claimedBy) { this.claimedBy = claimedBy; }
    /** Sets the volunteer. */
    public void setVolunteer(String volunteer) { this.volunteer = volunteer; }
}
