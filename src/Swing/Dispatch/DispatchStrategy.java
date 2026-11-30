package Swing.Dispatch;

import Swing.Foods.FoodItem;

import java.util.List;

/** [PATTERN: Strategy - Behavioral, supporting] Interchangeable ways of ordering the dispatch feed. */
public interface DispatchStrategy {
    String[] NAMES = {"Urgency first (shortest expiry)", "Volume first (highest quantity)"};

    /** Orders the given batches. */
    List<FoodItem> sortAndMatch(List<FoodItem> items);

    /** Returns the strategy for a dropdown index. */
    static DispatchStrategy of(int index) {
        return index == 0 ? new UrgencyFirstStrategy() : new VolumeFirstStrategy();
    }
}
