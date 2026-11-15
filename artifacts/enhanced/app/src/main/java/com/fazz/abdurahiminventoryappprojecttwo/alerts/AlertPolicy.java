package com.fazz.abdurahiminventoryappprojecttwo.alerts;

import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Decides which items need a new low-stock alert. An item is alerted once when it falls to or
 * below the threshold and becomes eligible again only after it is restocked above it.
 */
public final class AlertPolicy {

    /** Items to alert now, plus previously alerted items that no longer need tracking. */
    public static final class Decision {
        private final List<InventoryItem> newAlerts;
        private final Set<Integer> resolvedIds;

        Decision(List<InventoryItem> newAlerts, Set<Integer> resolvedIds) {
            this.newAlerts = Collections.unmodifiableList(newAlerts);
            this.resolvedIds = Collections.unmodifiableSet(resolvedIds);
        }

        public List<InventoryItem> getNewAlerts() {
            return newAlerts;
        }

        public Set<Integer> getResolvedIds() {
            return resolvedIds;
        }
    }

    public static boolean isLowStock(InventoryItem item, int threshold) {
        return item.getQuantity() <= threshold;
    }

    public Decision evaluate(List<InventoryItem> items, int threshold, Set<Integer> alreadyAlerted) {
        List<InventoryItem> newAlerts = new ArrayList<>();
        Set<Integer> stillLow = new HashSet<>();
        for (InventoryItem item : items) {
            if (!isLowStock(item, threshold)) {
                continue;
            }
            stillLow.add(item.getId());
            if (!alreadyAlerted.contains(item.getId())) {
                newAlerts.add(item);
            }
        }

        Set<Integer> resolved = new HashSet<>(alreadyAlerted);
        resolved.removeAll(stillLow);
        return new Decision(newAlerts, resolved);
    }
}
