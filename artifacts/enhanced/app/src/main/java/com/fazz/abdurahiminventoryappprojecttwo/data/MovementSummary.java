package com.fazz.abdurahiminventoryappprojecttwo.data;

/**
 * Aggregate report row for the items with the most stock movements in a recent time window.
 */
public final class MovementSummary {

    private final String itemName;
    private final int movementCount;
    private final int netDelta;

    public MovementSummary(String itemName, int movementCount, int netDelta) {
        this.itemName = itemName;
        this.movementCount = movementCount;
        this.netDelta = netDelta;
    }

    public String getItemName() {
        return itemName;
    }

    public int getMovementCount() {
        return movementCount;
    }

    public int getNetDelta() {
        return netDelta;
    }
}
