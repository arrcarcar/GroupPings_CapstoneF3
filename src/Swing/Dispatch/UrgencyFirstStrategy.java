package Swing.Dispatch;

import Swing.Foods.FoodItem;

import java.util.Comparator;
import java.util.List;

public class UrgencyFirstStrategy implements DispatchStrategy {
    /** Sorts by shortest time before expiry. */
    @Override
    public List<FoodItem> sortAndMatch(List<FoodItem> items) {
        return items.stream().sorted(Comparator.comparingInt(FoodItem::getHoursLeft)).toList();
    }
}
