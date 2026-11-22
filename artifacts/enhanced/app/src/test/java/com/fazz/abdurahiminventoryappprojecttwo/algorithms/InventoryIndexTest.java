package com.fazz.abdurahiminventoryappprojecttwo.algorithms;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class InventoryIndexTest {

    private final InventoryIndex index = new InventoryIndex();
    private final InventoryItem paper = new InventoryItem(1, "Printer Paper", 0, 5);
    private final InventoryItem labels = new InventoryItem(2, "Barcode Labels", 4, 5);
    private final InventoryItem boxes = new InventoryItem(3, "Shipping Boxes", 28, 5);

    @Before
    public void setUp() {
        index.rebuild(Arrays.asList(paper, labels, boxes));
    }

    @Test
    public void getById_isConstantTimeLookup() {
        assertEquals(paper, index.getById(1));
        assertNull(index.getById(99));
        assertEquals(3, index.size());
    }

    @Test
    public void searchPrefix_matchesWholeWordsInNames() {
        List<InventoryItem> matches = index.searchPrefix("bar");
        assertEquals(1, matches.size());
        assertEquals(labels, matches.get(0));

        List<InventoryItem> ship = index.searchPrefix("ship");
        assertEquals(1, ship.size());
        assertEquals(boxes.getId(), ship.get(0).getId());
    }

    @Test
    public void searchPrefix_emptyReturnsAll() {
        assertEquals(3, index.searchPrefix("").size());
        assertEquals(3, index.searchPrefix("   ").size());
    }

    @Test
    public void topNeedsReorder_returnsLowestRatioFirst() {
        List<InventoryItem> top = index.topNeedsReorder(2);
        assertEquals(Arrays.asList(paper, labels), top);
        assertTrue(index.topNeedsReorder(0).isEmpty());
    }

    @Test
    public void rebuild_replacesPreviousContents() {
        index.rebuild(Collections.singletonList(boxes));
        assertEquals(1, index.size());
        assertNull(index.getById(1));
        assertTrue(index.topNeedsReorder(5).isEmpty());
    }
}
