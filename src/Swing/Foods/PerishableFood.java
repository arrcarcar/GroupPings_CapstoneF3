package Swing.Foods;

public class PerishableFood extends FoodItem {
    public static final String TYPE = "Perishable";

    private final int hoursUntilExpiration;
    private final boolean requiresRefrigeration;

    /** Creates a perishable batch. */
    public PerishableFood(String id, String name, int qty, String donor,
                          int hoursUntilExpiration, boolean requiresRefrigeration) {
        super(id, name, qty, donor);
        this.hoursUntilExpiration = hoursUntilExpiration;
        this.requiresRefrigeration = requiresRefrigeration;
    }

    /** Safe while more than 2 hours remain. */
    @Override
    public boolean isSafeForDistribution() { return hoursUntilExpiration > 2; }

    /** Returns the hours until expiration. */
    @Override
    public int getHoursLeft() { return hoursUntilExpiration; }

    /** Returns the perishable type name. */
    @Override
    public String getTypeName() { return TYPE; }

    /** Returns hours and refrigeration flag. */
    @Override
    protected String extraCsv() { return hoursUntilExpiration + "," + requiresRefrigeration; }

    /** Returns a perishable copy with a new id and quantity. */
    @Override
    public FoodItem copyWith(String newId, int newQuantity) {
        return new PerishableFood(newId, getName(), newQuantity, getDonorName(),
                hoursUntilExpiration, requiresRefrigeration);
    }
}
