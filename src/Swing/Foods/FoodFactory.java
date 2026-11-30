package Swing.Foods;

/** [PATTERN: Factory Method - Creational] Chooses which FoodItem subclass to build, so no other class calls new PerishableFood/NonPerishableFood. */
public final class FoodFactory {
    public static final int FIELDS = 10;

    /** Private constructor: this class is only used statically. */
    private FoodFactory() {
    }

    /** Builds a perishable or non-perishable item. */
    public static FoodItem create(String id, boolean perishable, String name, int qty,
                                  String donor, int expiry, boolean flag) {
        return perishable
                ? new PerishableFood(id, name, qty, donor, expiry, flag)
                : new NonPerishableFood(id, name, qty, donor, expiry, flag);
    }

    /** Rebuilds an item from one row of inventory.txt. */
    public static FoodItem fromCsv(String[] f) {
        FoodItem item = create(f[1], PerishableFood.TYPE.equals(f[0]), f[2], Integer.parseInt(f[3]),
                f[4], Integer.parseInt(f[5]), Boolean.parseBoolean(f[6]));
        item.setStatus(f[7]);
        item.setClaimedBy(f[8]);
        item.setVolunteer(f[9]);
        return item;
    }
}
