package com.fazz.abdurahiminventoryappprojecttwo.data;

import java.util.List;

/**
 * The single source of truth for inventory data. Screens and ViewModels depend on this interface
 * rather than on Room or SQLite, so the storage engine can change without touching the UI.
 *
 * <p>Every method is scoped to a {@code userId}. That ownership filter is a security control: the
 * UI must pass the signed-in user from {@link com.fazz.abdurahiminventoryappprojecttwo.security.SessionManager},
 * and the implementation rejects access to another user's rows. Call off the main thread.</p>
 */
public interface InventoryRepository {

    /** Returns this user's items, sorted by name. */
    List<InventoryItem> getAllItems(long userId);

    /** Items at or below their own reorder threshold. */
    List<InventoryItem> getLowStockItems(long userId);

    boolean addItem(long userId, String itemName, int quantity, int reorderThreshold,
                    Long categoryId, String sku);

    boolean updateItem(long userId, int id, String itemName, int quantity, int reorderThreshold,
                       Long categoryId, String sku);

    boolean deleteItem(long userId, int id);

    List<CategoryTotal> totalsByCategory(long userId);

    List<MovementSummary> topMovementsSince(long userId, long sinceEpochMillis, int limit);

    /** Creates "Uncategorized" for a new account when it does not exist yet. */
    long ensureDefaultCategory(long userId);

    List<String> getCategoryNames(long userId);

    /** CSV export of the user's items for offline backup (automatic backups stay disabled). */
    String exportItemsCsv(long userId);
}
