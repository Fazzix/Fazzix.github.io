package com.fazz.abdurahiminventoryappprojecttwo.algorithms;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Compares the original O(n) scans with the indexed structures on 10,000 items. The assertions
 * check correctness and that the indexed path is not slower than a full scan for the same work.
 */
public class InventoryIndexBenchmarkTest {

    private static final int N = 10_000;
    private static final int LOOKUPS = 2_000;

    @Test
    public void indexedLookupAndPrefixSearchBeatLinearScans() {
        List<InventoryItem> items = buildItems(N);
        InventoryIndex index = new InventoryIndex();
        index.rebuild(items, 3);

        int targetId = N / 2;
        InventoryItem expected = items.get(targetId - 1);

        long linearLookupNs = 0;
        for (int i = 0; i < LOOKUPS; i++) {
            long start = System.nanoTime();
            InventoryItem found = linearFindById(items, targetId);
            linearLookupNs += System.nanoTime() - start;
            assertEquals(expected, found);
        }

        long hashLookupNs = 0;
        for (int i = 0; i < LOOKUPS; i++) {
            long start = System.nanoTime();
            InventoryItem found = index.getById(targetId);
            hashLookupNs += System.nanoTime() - start;
            assertEquals(expected, found);
        }

        String prefix = "item9";
        long linearPrefixNs = 0;
        List<InventoryItem> linearMatches = null;
        for (int i = 0; i < 50; i++) {
            long start = System.nanoTime();
            linearMatches = linearPrefix(items, prefix);
            linearPrefixNs += System.nanoTime() - start;
        }

        long triePrefixNs = 0;
        List<InventoryItem> trieMatches = null;
        for (int i = 0; i < 50; i++) {
            long start = System.nanoTime();
            trieMatches = index.searchPrefix(prefix);
            triePrefixNs += System.nanoTime() - start;
        }

        assertEquals(linearMatches.size(), trieMatches.size());
        assertTrue(
                "HashMap lookup should beat linear scan. linear=" + linearLookupNs
                        + "ns hash=" + hashLookupNs + "ns",
                hashLookupNs < linearLookupNs);
        assertTrue(
                "Trie prefix search should beat linear scan. linear=" + linearPrefixNs
                        + "ns trie=" + triePrefixNs + "ns",
                triePrefixNs < linearPrefixNs);

        List<InventoryItem> top = index.topNeedsReorder(10);
        assertEquals(10, top.size());
        assertEquals(0, top.get(0).getQuantity());
    }

    private static List<InventoryItem> buildItems(int count) {
        List<InventoryItem> items = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            int quantity = i <= 20 ? 0 : (i % 50);
            items.add(new InventoryItem(i, "Item" + i + " Stock", quantity));
        }
        return items;
    }

    private static InventoryItem linearFindById(List<InventoryItem> items, int id) {
        for (InventoryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    private static List<InventoryItem> linearPrefix(List<InventoryItem> items, String prefix) {
        String needle = prefix.toLowerCase(Locale.ROOT);
        List<InventoryItem> matches = new ArrayList<>();
        for (InventoryItem item : items) {
            for (String token : item.getItemName().toLowerCase(Locale.ROOT).split("\\s+")) {
                if (token.startsWith(needle)) {
                    matches.add(item);
                    break;
                }
            }
        }
        return matches;
    }
}
