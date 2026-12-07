package Swing.Dispatch;

import Swing.FileHandling.RecordStore;
import Swing.Foods.FoodFactory;
import Swing.Foods.FoodItem;
import Swing.Validation.InvalidInputException;
import Swing.Validation.ValidationManager;

import java.util.List;

// [PATTERN: Facade - Structural] Simple inventory operations for the GUI; hides RecordStore, FoodFactory, strategies and validation.
public final class DispatchManager {
    private final ValidationManager validation = new ValidationManager();
    private final RecordStore<FoodItem> store =
            new RecordStore<>("inventory.txt", FoodFactory.FIELDS, FoodFactory::fromCsv);
    private final List<FoodItem> inventory = store.all();
    private DispatchStrategy strategy = new UrgencyFirstStrategy();

    public void addFoodItem(boolean perishable, String name, String quantity, String expiry,
                            boolean flag, String donor) throws InvalidInputException {

        String cleanName = validation.text("Food name", name);
        int qty = validation.positiveInt("Quantity", quantity);
        int exp = validation.positiveInt("Expiration value", expiry);

        if (perishable && exp <= 2) {
            throw new InvalidInputException(
                    "Perishable food must have more than 2 hours before expiration.\nFood may become unsafe to eat."
            );
        }

        inventory.add(FoodFactory.create(
                newId(), perishable, cleanName, qty, donor, exp, flag
        ));

        store.save();
    }

    // Chooses how the feed is ordered.
    public void setStrategy(DispatchStrategy strategy) {
        this.strategy = strategy;
    }

    // Returns safe, available batches in the given or current order.
    public List<FoodItem> available() {
        return available(strategy);
    }

    public List<FoodItem> supplierDeliveries() {
        return withStatus(FoodItem.ON_ROUTE);
    }

    // Returns safe, available batches in the given or current order.
    public List<FoodItem> available(DispatchStrategy order) {
        return order.sortAndMatch(withStatus(FoodItem.AVAILABLE).stream()
                .filter(FoodItem::isSafeForDistribution).toList());
    }

    // Returns claimed and on-route batches.
    public List<FoodItem> activeDeliveries() {
        return withStatus(FoodItem.CLAIMED, FoodItem.ON_ROUTE);
    }


    // Shows the logged-in supplier's available products first.
    public List<FoodItem> availableForSupplier(String username) {
        return sortForSupplier(
                withStatus(FoodItem.AVAILABLE).stream()
                        .filter(FoodItem::isSafeForDistribution)
                        .toList(),
                username
        );
    }

    // Shows the logged-in supplier's deliveries first.
    public List<FoodItem> activeDeliveriesForSupplier(String username) {
        return sortForSupplier(
                withStatus(FoodItem.CLAIMED, FoodItem.ON_ROUTE),
                username
        );
    }
    // Places the supplier's own products first, then other suppliers' products.
    private List<FoodItem> sortForSupplier(
            List<FoodItem> items,
            String username
    ) {
        List<FoodItem> ownItems = items.stream()
                .filter(item -> isOwnedBy(item, username))
                .toList();

        List<FoodItem> otherItems = items.stream()
                .filter(item -> !isOwnedBy(item, username))
                .toList();

        return java.util.stream.Stream.concat(
                strategy.sortAndMatch(ownItems).stream(),
                strategy.sortAndMatch(otherItems).stream()
        ).toList();
    }

    // Checks whether the food belongs to the logged-in supplier.
    private boolean isOwnedBy(FoodItem item, String username) {
        String donor = item.getDonorName();

        return donor.equals(username)
                || donor.startsWith(username + " (");
    }
    // Returns active deliveries belonging to a specific recipient.
    public List<FoodItem> recipientDeliveries(String recipient) {
        return inventory.stream()
                .filter(item -> item.getClaimedBy().equals(recipient))
                .filter(item -> List.of(
                        FoodItem.CLAIMED,
                        FoodItem.ON_ROUTE,
                        FoodItem.PICKED_UP
                ).contains(item.getStatus()))
                .toList();
    }
    // Claims all or part of a batch for a recipient.
    public void claim(String id, String recipient, int amount) throws InvalidInputException {
        FoodItem item = require(id, FoodItem.AVAILABLE, "That batch is no longer available.");
        checkAmount(item, amount);
        FoodItem taken = amount < item.getQuantity() ? splitOff(item, amount) : item;
        taken.setStatus(FoodItem.CLAIMED);
        taken.setClaimedBy(recipient);
        store.save();
    }

    // Assigns a volunteer to a claimed batch.
    public void assignVolunteer(String id, String volunteer, String recipient) throws InvalidInputException {

        FoodItem item = require(id, FoodItem.CLAIMED, "Select a CLAIMED batch first.");

        if (!recipient.equals(item.getClaimedBy())) {
            throw new InvalidInputException(
                    "You cannot assign a volunteer to another recipient's delivery."
            );
        }

        item.setVolunteer(validation.text("Volunteer name", volunteer));
        item.setStatus(FoodItem.ON_ROUTE);
        store.save();
    }

    // Marks a picked-up batch as delivered.
    public void markDelivered(String id, String recipient)
            throws InvalidInputException {

        FoodItem item = require(
                id,
                FoodItem.PICKED_UP,
                "Wait for the supplier to mark this as PICKED UP first."
        );

        if (!recipient.equals(item.getClaimedBy())) {
            throw new InvalidInputException(
                    "You cannot mark another recipient's delivery as delivered."
            );
        }

        item.setStatus(FoodItem.DELIVERED);
        store.save();
    }

    // Marks an on-route batch as picked up by the volunteer.
    public void markPickedUp(String id, String supplierUsername)
            throws InvalidInputException {

        FoodItem item = require(
                id,
                FoodItem.ON_ROUTE,
                "Select an ON ROUTE delivery."
        );

        String donor = item.getDonorName();

        if (!donor.equals(supplierUsername)
                && !donor.startsWith(supplierUsername + " (")) {

            throw new InvalidInputException(
                    "You cannot modify another supplier's product."
            );
        }

        item.setStatus(FoodItem.PICKED_UP);
        store.save();
    }


    // Returns how many unreadable lines were skipped while loading.
    public int skippedRecords() {
        return store.skipped();
    }

    // Returns the batches that have any of the given statuses.
    private List<FoodItem> withStatus(String... statuses) {
        return inventory.stream().filter(i -> List.of(statuses).contains(i.getStatus())).toList();
    }

    // Rejects amounts that are not between 1 and the batch quantity.
    private void checkAmount(FoodItem item, int amount) throws InvalidInputException {
        if (amount <= 0 || amount > item.getQuantity()) {
            throw new InvalidInputException("You can only take 1 to " + item.getQuantity()
                    + " of " + item.getName() + ".");
        }
    }

    // Moves part of a batch into a new batch.
    private FoodItem splitOff(FoodItem item, int amount) {
        item.setQuantity(item.getQuantity() - amount);
        FoodItem part = item.copyWith(partId(item), amount);
        inventory.add(part);
        return part;
    }

    // Finds a batch with the given status or throws the given message.
    private FoodItem require(String id, String status, String message) throws InvalidInputException {
        return inventory.stream()
                .filter(i -> i.getBatchId().equals(id) && i.getStatus().equals(status))
                .findFirst()
                .orElseThrow(() -> new InvalidInputException(message));
    }

    // Creates the id of a claimed part from its parent, such as B001-1.
    private String partId(FoodItem item) {
        String root = rootId(item);
        long parts = inventory.stream().filter(i -> i.getBatchId().startsWith(root + "-")).count();
        return root + "-" + (parts + 1);
    }

    // Returns the id without the part suffix (B001-2 becomes B001).
    private String rootId(FoodItem item) {
        return item.getBatchId().split("-")[0];
    }

    // Creates the next batch id (B001, B002, ...), ignoring the -1, -2 suffixes of claimed parts.
    private String newId() {
        int max = inventory.stream()
                .map(i -> rootId(i).replaceAll("\\D", ""))
                .filter(digits -> !digits.isEmpty())
                .mapToInt(Integer::parseInt)
                .max().orElse(0);
        return String.format("B%03d", max + 1);
    }
}