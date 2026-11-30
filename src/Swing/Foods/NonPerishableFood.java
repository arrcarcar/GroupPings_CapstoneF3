package Swing.Foods;

public class NonPerishableFood extends FoodItem {
    public static final String TYPE = "Non-perishable";

    private final int daysUntilBestBefore;
    private final boolean packagingIntact;

    /** Creates a non-perishable batch. */
    public NonPerishableFood(String id, String name, int qty, String donor,
                             int daysUntilBestBefore, boolean packagingIntact) {
        super(id, name, qty, donor);
        this.daysUntilBestBefore = daysUntilBestBefore;
        this.packagingIntact = packagingIntact;
    }

    /** Safe while best-before is in the future and packaging is intact. */
    @Override
    public boolean isSafeForDistribution() { return daysUntilBestBefore > 0 && packagingIntact; }

    /** Returns days until best-before converted to hours. */
    @Override
    public int getHoursLeft() { return daysUntilBestBefore * 24; }

    /** Returns the non-perishable type name. */
    @Override
    public String getTypeName() { return TYPE; }

    /** Returns days and packaging flag. */
    @Override
    protected String extraCsv() { return daysUntilBestBefore + "," + packagingIntact; }

    /** Returns a non-perishable copy with a new id and quantity. */
    @Override
    public FoodItem copyWith(String newId, int newQuantity) {
        return new NonPerishableFood(newId, getName(), newQuantity, getDonorName(),
                daysUntilBestBefore, packagingIntact);
    }
}
