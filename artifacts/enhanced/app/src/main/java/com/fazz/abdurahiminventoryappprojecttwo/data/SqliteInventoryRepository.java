package com.fazz.abdurahiminventoryappprojecttwo.data;

import java.util.List;

/**
 * {@link InventoryRepository} backed by the app's SQLite database.
 */
public final class SqliteInventoryRepository implements InventoryRepository {

    private final DatabaseHelper databaseHelper;

    public SqliteInventoryRepository(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    @Override
    public List<InventoryItem> getAllItems() {
        return databaseHelper.getAllInventoryItems();
    }

    @Override
    public boolean addItem(String itemName, int quantity) {
        return databaseHelper.addInventoryItem(itemName, quantity);
    }

    @Override
    public boolean updateItem(int id, String itemName, int quantity) {
        return databaseHelper.updateInventoryItem(id, itemName, quantity);
    }

    @Override
    public boolean deleteItem(int id) {
        return databaseHelper.deleteInventoryItem(id);
    }
}
