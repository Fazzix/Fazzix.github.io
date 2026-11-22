package com.fazz.abdurahiminventoryappprojecttwo.data;

import java.util.Objects;

/**
 * Immutable snapshot of one inventory row for the UI and algorithms layers.
 *
 * <p>Enhancement Three adds ownership ({@code userId}), optional category, SKU, a per-item
 * reorder threshold, and {@code updatedAt} so low-stock rules and reports no longer depend only
 * on a single app-wide setting.</p>
 */
public final class InventoryItem {

    private final int id;
    private final int userId;
    private final Integer categoryId;
    private final String categoryName;
    private final String itemName;
    private final String sku;
    private final int quantity;
    private final int reorderThreshold;
    private final long updatedAt;

    public InventoryItem(int id, int userId, Integer categoryId, String categoryName,
                         String itemName, String sku, int quantity, int reorderThreshold,
                         long updatedAt) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.itemName = itemName;
        this.sku = sku;
        this.quantity = quantity;
        this.reorderThreshold = reorderThreshold;
        this.updatedAt = updatedAt;
    }

    /** Convenience constructor used by older unit tests that only care about id/name/quantity. */
    public InventoryItem(int id, String itemName, int quantity) {
        this(id, itemName, quantity, 0);
    }

    /** Test helper that sets a per-item reorder threshold. */
    public InventoryItem(int id, String itemName, int quantity, int reorderThreshold) {
        this(id, -1, null, null, itemName, "", quantity, reorderThreshold, 0L);
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName == null ? "" : categoryName;
    }

    public String getItemName() {
        return itemName;
    }

    public String getSku() {
        return sku == null ? "" : sku;
    }

    public int getQuantity() {
        return quantity;
    }

    /** Alert when {@link #quantity} is at or below this value. */
    public int getReorderThreshold() {
        return reorderThreshold;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    /** True when stock has reached the item's own reorder threshold. */
    public boolean isLowStock() {
        return quantity <= reorderThreshold;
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
        return id == that.id
                && userId == that.userId
                && quantity == that.quantity
                && reorderThreshold == that.reorderThreshold
                && updatedAt == that.updatedAt
                && Objects.equals(categoryId, that.categoryId)
                && Objects.equals(categoryName, that.categoryName)
                && Objects.equals(itemName, that.itemName)
                && Objects.equals(sku, that.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, categoryId, categoryName, itemName, sku, quantity,
                reorderThreshold, updatedAt);
    }
}
