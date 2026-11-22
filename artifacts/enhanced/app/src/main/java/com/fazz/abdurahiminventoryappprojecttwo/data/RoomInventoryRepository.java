package com.fazz.abdurahiminventoryappprojecttwo.data;

import com.fazz.abdurahiminventoryappprojecttwo.data.room.CategoryEntity;
import com.fazz.abdurahiminventoryappprojecttwo.data.room.InventoryRoomDatabase;
import com.fazz.abdurahiminventoryappprojecttwo.data.room.ItemDao;
import com.fazz.abdurahiminventoryappprojecttwo.data.room.ItemEntity;
import com.fazz.abdurahiminventoryappprojecttwo.data.room.ItemWithCategory;
import com.fazz.abdurahiminventoryappprojecttwo.data.room.StockMovementEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Room-backed inventory access with ownership checks and transactional audit logging.
 *
 * <p>Quantity updates write the item row and a {@code stock_movements} row in one transaction so a
 * crash cannot leave history out of sync with the current quantity.</p>
 */
public final class RoomInventoryRepository implements InventoryRepository {

    private final InventoryRoomDatabase database;
    private final ItemDao itemDao;

    public RoomInventoryRepository(InventoryRoomDatabase database) {
        this.database = database;
        this.itemDao = database.itemDao();
    }

    @Override
    public List<InventoryItem> getAllItems(long userId) {
        return mapItems(itemDao.getAllForUser(userId));
    }

    @Override
    public List<InventoryItem> getLowStockItems(long userId) {
        return mapItems(itemDao.getLowStockForUser(userId));
    }

    @Override
    public boolean addItem(long userId, String itemName, int quantity, int reorderThreshold,
                           Long categoryId, String sku) {
        if (quantity < 0 || reorderThreshold < 0) {
            return false;
        }
        long category = categoryId != null ? categoryId : ensureDefaultCategory(userId);
        long now = System.currentTimeMillis();
        final boolean[] saved = {false};
        database.runInTransaction(() -> {
            ItemEntity entity = new ItemEntity(
                    userId, category, itemName, sku == null ? "" : sku,
                    quantity, reorderThreshold, now);
            long itemId = itemDao.insert(entity);
            if (itemId > 0) {
                database.stockMovementDao().insert(new StockMovementEntity(
                        itemId, userId, quantity, "Initial stock", now));
                saved[0] = true;
            }
        });
        return saved[0];
    }

    @Override
    public boolean updateItem(long userId, int id, String itemName, int quantity, int reorderThreshold,
                              Long categoryId, String sku) {
        if (quantity < 0 || reorderThreshold < 0) {
            return false;
        }
        final boolean[] saved = {false};
        database.runInTransaction(() -> {
            ItemEntity existing = itemDao.findForUser(id, userId);
            // null means the row is missing or belongs to someone else — both are denied.
            if (existing == null) {
                return;
            }
            int delta = quantity - existing.quantity;
            existing.name = itemName;
            existing.sku = sku == null ? "" : sku;
            existing.quantity = quantity;
            existing.reorderThreshold = reorderThreshold;
            existing.categoryId = categoryId != null ? categoryId : existing.categoryId;
            existing.updatedAt = System.currentTimeMillis();
            if (itemDao.update(existing) > 0) {
                if (delta != 0) {
                    database.stockMovementDao().insert(new StockMovementEntity(
                            existing.id, userId, delta, "Manual adjustment", existing.updatedAt));
                }
                saved[0] = true;
            }
        });
        return saved[0];
    }

    @Override
    public boolean deleteItem(long userId, int id) {
        // DELETE ... AND user_id = :userId prevents cross-account deletes by guessed ids.
        return itemDao.deleteForUser(id, userId) > 0;
    }

    @Override
    public List<CategoryTotal> totalsByCategory(long userId) {
        return itemDao.totalsByCategory(userId);
    }

    @Override
    public List<MovementSummary> topMovementsSince(long userId, long sinceEpochMillis, int limit) {
        return database.stockMovementDao().topMovedSince(userId, sinceEpochMillis, limit);
    }

    @Override
    public long ensureDefaultCategory(long userId) {
        Long existing = database.categoryDao().findIdByName(userId, "Uncategorized");
        if (existing != null) {
            return existing;
        }
        return database.categoryDao().insert(new CategoryEntity(userId, "Uncategorized"));
    }

    @Override
    public List<String> getCategoryNames(long userId) {
        List<String> names = new ArrayList<>();
        for (CategoryEntity category : database.categoryDao().getForUser(userId)) {
            names.add(category.name);
        }
        return names;
    }

    @Override
    public String exportItemsCsv(long userId) {
        StringBuilder csv = new StringBuilder();
        csv.append("id,name,sku,quantity,reorder_threshold,category,updated_at\n");
        for (InventoryItem item : getAllItems(userId)) {
            csv.append(item.getId()).append(',')
                    .append(escape(item.getItemName())).append(',')
                    .append(escape(item.getSku())).append(',')
                    .append(item.getQuantity()).append(',')
                    .append(item.getReorderThreshold()).append(',')
                    .append(escape(item.getCategoryName())).append(',')
                    .append(item.getUpdatedAt()).append('\n');
        }
        return csv.toString();
    }

    private static List<InventoryItem> mapItems(List<ItemWithCategory> rows) {
        List<InventoryItem> items = new ArrayList<>(rows.size());
        for (ItemWithCategory row : rows) {
            ItemEntity item = row.item;
            items.add(new InventoryItem(
                    (int) item.id,
                    (int) item.userId,
                    item.categoryId == null ? null : item.categoryId.intValue(),
                    row.categoryName,
                    item.name,
                    item.sku,
                    item.quantity,
                    item.reorderThreshold,
                    item.updatedAt));
        }
        return items;
    }

    private static String escape(String value) {
        if (value == null) {
            return "\"\"";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
