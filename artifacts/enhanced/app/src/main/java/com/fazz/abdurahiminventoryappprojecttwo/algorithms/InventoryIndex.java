package com.fazz.abdurahiminventoryappprojecttwo.algorithms;

import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * In-memory index over the current inventory snapshot. A {@link HashMap} gives average O(1)
 * lookup by ID, a {@link NameTrie} supports search-as-you-type, and a min-heap ranks the items
 * that most urgently need reordering by each item's stock ratio
 * {@code quantity / max(reorderThreshold, 1)}.
 */
public final class InventoryIndex {

    private final Map<Integer, InventoryItem> byId = new HashMap<>();
    private NameTrie nameTrie = new NameTrie();
    private PriorityQueue<InventoryItem> lowStockHeap =
            new PriorityQueue<>(perItemUrgencyComparator());

    /**
     * Rebuilds every structure from a full list. Cost is O(n · m) across names and O(n log n)
     * to fill the heap. Low-stock membership uses each item's own reorder threshold.
     */
    public synchronized void rebuild(List<InventoryItem> items) {
        byId.clear();
        nameTrie = new NameTrie();
        lowStockHeap = new PriorityQueue<>(perItemUrgencyComparator());
        if (items == null) {
            return;
        }
        for (InventoryItem item : items) {
            byId.put(item.getId(), item);
            for (String token : tokens(item.getItemName())) {
                nameTrie.insert(token, item.getId());
            }
            if (item.isLowStock()) {
                lowStockHeap.offer(item);
            }
        }
    }

    /**
     * @deprecated Prefer {@link #rebuild(List)}; the threshold argument is ignored because each
     * item now carries its own reorder threshold.
     */
    @Deprecated
    public synchronized void rebuild(List<InventoryItem> items, int ignoredThreshold) {
        rebuild(items);
    }

    /** Average O(1) lookup by primary key. */
    public synchronized InventoryItem getById(int id) {
        return byId.get(id);
    }

    public synchronized int size() {
        return byId.size();
    }

    /**
     * Items whose name contains a word starting with {@code prefix}. An empty prefix returns
     * every item. Results are not sorted; callers apply {@link InventorySorter}.
     */
    public synchronized List<InventoryItem> searchPrefix(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            return new ArrayList<>(byId.values());
        }
        Set<Integer> ids = nameTrie.searchPrefix(prefix.trim().toLowerCase(Locale.ROOT));
        List<InventoryItem> matches = new ArrayList<>(ids.size());
        for (Integer id : ids) {
            InventoryItem item = byId.get(id);
            if (item != null) {
                matches.add(item);
            }
        }
        return matches;
    }

    /**
     * The {@code limit} most urgent low-stock items in O(k log n) time. A heap copy is drained
     * so the index itself is left intact.
     */
    public synchronized List<InventoryItem> topNeedsReorder(int limit) {
        if (limit <= 0 || lowStockHeap.isEmpty()) {
            return Collections.emptyList();
        }
        PriorityQueue<InventoryItem> copy = new PriorityQueue<>(lowStockHeap);
        List<InventoryItem> top = new ArrayList<>(Math.min(limit, copy.size()));
        while (!copy.isEmpty() && top.size() < limit) {
            top.add(copy.poll());
        }
        return top;
    }

    static Comparator<InventoryItem> perItemUrgencyComparator() {
        return (left, right) -> {
            double leftRatio = (double) left.getQuantity() / Math.max(left.getReorderThreshold(), 1);
            double rightRatio = (double) right.getQuantity() / Math.max(right.getReorderThreshold(), 1);
            int compared = Double.compare(leftRatio, rightRatio);
            if (compared != 0) {
                return compared;
            }
            return Integer.compare(left.getId(), right.getId());
        };
    }

    static List<String> tokens(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String[] parts = name.toLowerCase(Locale.ROOT).trim().split("\\s+");
        List<String> tokens = new ArrayList<>(parts.length);
        Collections.addAll(tokens, parts);
        return tokens;
    }
}
