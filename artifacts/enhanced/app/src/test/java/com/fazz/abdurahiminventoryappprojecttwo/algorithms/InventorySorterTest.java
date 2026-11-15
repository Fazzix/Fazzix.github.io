package com.fazz.abdurahiminventoryappprojecttwo.algorithms;

import static org.junit.Assert.assertEquals;

import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class InventorySorterTest {

    @Test
    public void mergeSort_byNameIsCaseInsensitiveAndStableOnTies() {
        InventoryItem a1 = new InventoryItem(1, "alpha", 5);
        InventoryItem a2 = new InventoryItem(2, "Alpha", 9);
        InventoryItem b = new InventoryItem(3, "beta", 1);
        List<InventoryItem> sorted = InventorySorter.mergeSort(
                Arrays.asList(b, a2, a1),
                InventorySorter.comparatorFor(InventorySorter.Field.NAME, 0));
        // Equal names (ignoring case) break ties by id, so a1 precedes a2.
        assertEquals(Arrays.asList(a1, a2, b), sorted);
    }

    @Test
    public void mergeSort_byQuantityKeepsEqualQuantitiesInOriginalOrder() {
        InventoryItem first = new InventoryItem(10, "first", 4);
        InventoryItem second = new InventoryItem(20, "second", 4);
        InventoryItem third = new InventoryItem(30, "third", 1);
        List<InventoryItem> sorted = InventorySorter.mergeSort(
                Arrays.asList(first, second, third),
                InventorySorter.comparatorFor(InventorySorter.Field.QUANTITY_ASC, 0));
        assertEquals(Arrays.asList(third, first, second), sorted);
    }

    @Test
    public void mergeSort_byStockRatioUsesThreshold() {
        InventoryItem urgent = new InventoryItem(1, "urgent", 0);
        InventoryItem medium = new InventoryItem(2, "medium", 5);
        InventoryItem ok = new InventoryItem(3, "ok", 50);
        List<InventoryItem> sorted = InventorySorter.mergeSort(
                Arrays.asList(ok, medium, urgent),
                InventorySorter.comparatorFor(InventorySorter.Field.STOCK_RATIO_ASC, 10));
        assertEquals(Arrays.asList(urgent, medium, ok), sorted);
    }
}
