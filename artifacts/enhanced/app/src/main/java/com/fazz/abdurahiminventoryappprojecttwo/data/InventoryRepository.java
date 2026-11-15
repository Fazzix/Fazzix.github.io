package com.fazz.abdurahiminventoryappprojecttwo.data;

import java.util.List;

/**
 * The single source of truth for inventory data. Screens and ViewModels depend on this interface
 * rather than on SQLite, so the storage engine can change without touching the UI.
 * Implementations must be called off the main thread.
 */
public interface InventoryRepository {

    /** Returns every item, sorted by name. */
    List<InventoryItem> getAllItems();

    boolean addItem(String itemName, int quantity);

    boolean updateItem(int id, String itemName, int quantity);

    boolean deleteItem(int id);
}
