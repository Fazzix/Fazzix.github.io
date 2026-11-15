package com.fazz.abdurahiminventoryappprojecttwo.data;

import java.util.Objects;

/**
 * Immutable snapshot of one inventory row.
 */
public final class InventoryItem {

    private final int id;
    private final String itemName;
    private final int quantity;

    public InventoryItem(int id, String itemName, int quantity) {
        this.id = id;
        this.itemName = itemName;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof InventoryItem)) {
            return false;
        }
        InventoryItem that = (InventoryItem) other;
        return id == that.id && quantity == that.quantity && Objects.equals(itemName, that.itemName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, itemName, quantity);
    }
}
