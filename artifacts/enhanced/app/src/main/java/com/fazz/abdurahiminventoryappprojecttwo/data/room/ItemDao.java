package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.fazz.abdurahiminventoryappprojecttwo.data.CategoryTotal;

import java.util.List;

/**
 * Item access always filters by {@code user_id}. That is the main security boundary for inventory
 * data: one account cannot read or change another account's rows even if it guesses an item id.
 */
@Dao
public interface ItemDao {

    @Insert
    long insert(ItemEntity item);

    @Update
    int update(ItemEntity item);

    @Query("DELETE FROM items WHERE id = :itemId AND user_id = :userId")
    int deleteForUser(long itemId, long userId);

    @Query("SELECT * FROM items WHERE id = :itemId AND user_id = :userId LIMIT 1")
    ItemEntity findForUser(long itemId, long userId);

    @Query("SELECT items.*, categories.name AS category_name FROM items "
            + "LEFT JOIN categories ON categories.id = items.category_id "
            + "WHERE items.user_id = :userId "
            + "ORDER BY items.name COLLATE NOCASE ASC")
    List<ItemWithCategory> getAllForUser(long userId);

    @Query("SELECT items.*, categories.name AS category_name FROM items "
            + "LEFT JOIN categories ON categories.id = items.category_id "
            + "WHERE items.user_id = :userId AND items.quantity <= items.reorder_threshold "
            + "ORDER BY items.quantity ASC, items.name COLLATE NOCASE ASC")
    List<ItemWithCategory> getLowStockForUser(long userId);

    @Query("SELECT COALESCE(categories.name, 'Uncategorized') AS categoryName, "
            + "COUNT(items.id) AS itemCount, "
            + "COALESCE(SUM(items.quantity), 0) AS totalQuantity "
            + "FROM items "
            + "LEFT JOIN categories ON categories.id = items.category_id "
            + "WHERE items.user_id = :userId "
            + "GROUP BY COALESCE(categories.name, 'Uncategorized') "
            + "ORDER BY categoryName COLLATE NOCASE ASC")
    List<CategoryTotal> totalsByCategory(long userId);
}
