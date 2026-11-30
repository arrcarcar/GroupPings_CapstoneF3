package Swing.Dispatch;

import Swing.Foods.FoodItem;

import java.util.Comparator;
import java.util.List;

public class VolumeFirstStrategy implements DispatchStrategy {
    /** Sorts by highest quantity. */
    @Override
    public List<FoodItem> sortAndMatch(List<FoodItem> items) {
        return items.stream().sorted(Comparator.comparingInt(FoodItem::getQuantity).reversed()).toList();
    }
}
