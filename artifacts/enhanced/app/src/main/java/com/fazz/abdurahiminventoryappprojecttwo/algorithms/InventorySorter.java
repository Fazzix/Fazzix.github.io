package com.fazz.abdurahiminventoryappprojecttwo.algorithms;

import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Stable merge sort for inventory lists. Ties keep their original relative order, which matters
 * when sorting by quantity or stock ratio and several items share the same value.
 */
public final class InventorySorter {

    public enum Field {
        NAME,
        QUANTITY_ASC,
        STOCK_RATIO_ASC
    }

    private InventorySorter() {
    }

    public static Comparator<InventoryItem> comparatorFor(Field field, int threshold) {
        switch (field) {
            case QUANTITY_ASC:
                return Comparator.comparingInt(InventoryItem::getQuantity)
                        .thenComparing(InventoryItem::getId);
            case STOCK_RATIO_ASC:
                // Prefer each item's own reorder threshold; fall back to the screen default.
                return (left, right) -> {
                    int leftThreshold = Math.max(
                            left.getReorderThreshold() > 0 ? left.getReorderThreshold() : threshold, 1);
                    int rightThreshold = Math.max(
                            right.getReorderThreshold() > 0 ? right.getReorderThreshold() : threshold, 1);
                    double leftRatio = (double) left.getQuantity() / leftThreshold;
                    double rightRatio = (double) right.getQuantity() / rightThreshold;
                    int compared = Double.compare(leftRatio, rightRatio);
                    if (compared != 0) {
                        return compared;
                    }
                    return Integer.compare(left.getId(), right.getId());
                };
            case NAME:
            default:
                return (left, right) -> {
                    int compared = left.getItemName().toLowerCase(Locale.ROOT)
                            .compareTo(right.getItemName().toLowerCase(Locale.ROOT));
                    if (compared != 0) {
                        return compared;
                    }
                    return Integer.compare(left.getId(), right.getId());
                };
        }
    }

    /** Returns a new list sorted in O(n log n) time. The input list is not modified. */
    public static List<InventoryItem> mergeSort(List<InventoryItem> items,
                                                Comparator<InventoryItem> comparator) {
        if (items == null || items.isEmpty()) {
            return Collections.emptyList();
        }
        List<InventoryItem> copy = new ArrayList<>(items);
        List<InventoryItem> buffer = new ArrayList<>(Collections.nCopies(copy.size(), null));
        mergeSortRange(copy, buffer, 0, copy.size(), comparator);
        return copy;
    }

    private static void mergeSortRange(List<InventoryItem> data, List<InventoryItem> buffer,
                                       int start, int end, Comparator<InventoryItem> comparator) {
        int length = end - start;
        if (length <= 1) {
            return;
        }
        int mid = start + length / 2;
        mergeSortRange(data, buffer, start, mid, comparator);
        mergeSortRange(data, buffer, mid, end, comparator);
        merge(data, buffer, start, mid, end, comparator);
    }

    private static void merge(List<InventoryItem> data, List<InventoryItem> buffer,
                              int start, int mid, int end, Comparator<InventoryItem> comparator) {
        int left = start;
        int right = mid;
        int out = start;
        while (left < mid && right < end) {
            // <= keeps equal elements in their original order (stable).
            if (comparator.compare(data.get(left), data.get(right)) <= 0) {
                buffer.set(out++, data.get(left++));
            } else {
                buffer.set(out++, data.get(right++));
            }
        }
        while (left < mid) {
            buffer.set(out++, data.get(left++));
        }
        while (right < end) {
            buffer.set(out++, data.get(right++));
        }
        for (int i = start; i < end; i++) {
            data.set(i, buffer.get(i));
        }
    }
}
