package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.fazz.abdurahiminventoryappprojecttwo.data.MovementSummary;

import java.util.List;

/** Audit-log inserts and aggregate movement reports. */
@Dao
public interface StockMovementDao {

    @Insert
    long insert(StockMovementEntity movement);

    @Query("SELECT items.name AS itemName, "
            + "COUNT(stock_movements.id) AS movementCount, "
            + "COALESCE(SUM(stock_movements.delta), 0) AS netDelta "
            + "FROM stock_movements "
            + "INNER JOIN items ON items.id = stock_movements.item_id "
            + "WHERE stock_movements.user_id = :userId "
            + "AND stock_movements.created_at >= :sinceEpochMillis "
            + "GROUP BY items.id "
            + "ORDER BY movementCount DESC, items.name COLLATE NOCASE ASC "
            + "LIMIT :limit")
    List<MovementSummary> topMovedSince(long userId, long sinceEpochMillis, int limit);
}
