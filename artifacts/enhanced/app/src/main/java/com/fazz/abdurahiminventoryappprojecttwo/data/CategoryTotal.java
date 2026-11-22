package com.fazz.abdurahiminventoryappprojecttwo.data;

/**
 * Aggregate report row: how many items and total units sit in one category for the signed-in user.
 */
public final class CategoryTotal {

    private final String categoryName;
    private final int itemCount;
    private final int totalQuantity;

    public CategoryTotal(String categoryName, int itemCount, int totalQuantity) {
        this.categoryName = categoryName;
        this.itemCount = itemCount;
        this.totalQuantity = totalQuantity;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getItemCount() {
        return itemCount;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }
}
