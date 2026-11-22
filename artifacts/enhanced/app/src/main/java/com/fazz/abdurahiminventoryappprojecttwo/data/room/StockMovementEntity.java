package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Audit row for every quantity change. Recording history in the same transaction as the item
 * update makes stock changes explainable later (who changed what, by how much, and why).
 */
@Entity(
        tableName = "stock_movements",
        foreignKeys = {
                @ForeignKey(
                        entity = ItemEntity.class,
                        parentColumns = "id",
                        childColumns = "item_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "id",
                        childColumns = "user_id",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = "item_id"),
                @Index(value = "user_id"),
                @Index(value = "created_at")
        }
)
public class StockMovementEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "item_id")
    public long itemId;

    @ColumnInfo(name = "user_id")
    public long userId;

    @ColumnInfo(name = "delta")
    public int delta;

    @NonNull
    @ColumnInfo(name = "reason")
    public String reason;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public StockMovementEntity(long itemId, long userId, int delta, @NonNull String reason,
                               long createdAt) {
        this.itemId = itemId;
        this.userId = userId;
        this.delta = delta;
        this.reason = reason;
        this.createdAt = createdAt;
    }
}
