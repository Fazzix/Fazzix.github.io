package com.fazz.abdurahiminventoryappprojecttwo.alerts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AlertPolicyTest {

    private final AlertPolicy policy = new AlertPolicy();

    private final InventoryItem paper = new InventoryItem(1, "Printer Paper", 0);
    private final InventoryItem labels = new InventoryItem(2, "Barcode Labels", 4);
    private final InventoryItem boxes = new InventoryItem(3, "Shipping Boxes", 28);

    @Test
    public void defaultThresholdAlertsOnlyOutOfStock() {
        AlertPolicy.Decision decision = policy.evaluate(
                Arrays.asList(paper, labels, boxes), 0, Collections.emptySet());
        assertEquals(Collections.singletonList(paper), decision.getNewAlerts());
    }

    @Test
    public void thresholdIsInclusive() {
        AlertPolicy.Decision decision = policy.evaluate(
                Arrays.asList(paper, labels, boxes), 4, Collections.emptySet());
        assertEquals(Arrays.asList(paper, labels), decision.getNewAlerts());
    }

    @Test
    public void alreadyAlertedItemsAreNotAlertedAgain() {
        List<InventoryItem> items = Arrays.asList(paper, labels);
        Set<Integer> alerted = new HashSet<>(Collections.singletonList(1));

        AlertPolicy.Decision decision = policy.evaluate(items, 4, alerted);
        assertEquals(Collections.singletonList(labels), decision.getNewAlerts());
        assertTrue(decision.getResolvedIds().isEmpty());
    }

    @Test
    public void restockedOrDeletedItemsAreResolved() {
        InventoryItem restockedPaper = new InventoryItem(1, "Printer Paper", 50);
        Set<Integer> alerted = new HashSet<>(Arrays.asList(1, 99));

        AlertPolicy.Decision decision = policy.evaluate(Collections.singletonList(restockedPaper), 0, alerted);
        assertTrue(decision.getNewAlerts().isEmpty());
        assertEquals(new HashSet<>(Arrays.asList(1, 99)), decision.getResolvedIds());
    }

    @Test
    public void itemAlertsAgainAfterRestockAndSecondDrop() {
        Set<Integer> alerted = new HashSet<>();
        alerted.add(1);

        AlertPolicy.Decision restocked = policy.evaluate(
                Collections.singletonList(new InventoryItem(1, "Printer Paper", 10)), 0, alerted);
        alerted.removeAll(restocked.getResolvedIds());

        AlertPolicy.Decision droppedAgain = policy.evaluate(Collections.singletonList(paper), 0, alerted);
        assertEquals(Collections.singletonList(paper), droppedAgain.getNewAlerts());
    }
}
