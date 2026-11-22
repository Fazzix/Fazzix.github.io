package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Inventory item owned by exactly one user.
 *
 * <p>CHECK constraints for non-negative {@code quantity} and {@code reorder_threshold} are created
 * in {@link InventoryMigrations} because Room annotations alone do not emit those SQL checks.
 * Indexes on {@code (user_id, name)} and {@code (user_id, quantity)} match the common list and
 * low-stock queries.</p>
 */
@Entity(
        tableName = "items",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "id",
                        childColumns = "user_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = CategoryEntity.class,
                        parentColumns = "id",
                        childColumns = "category_id",
                        onDelete = ForeignKey.SET_NULL
                )
        },
        indices = {
                @Index(value = "user_id"),
                @Index(value = "category_id"),
                @Index(value = {"user_id", "name"}),
                @Index(value = {"user_id", "quantity"})
        }
)
public class ItemEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "user_id")
    public long userId;

    @Nullable
    @ColumnInfo(name = "category_id")
    public Long categoryId;

    @NonNull
    @ColumnInfo(name = "name")
    public String name;

    @NonNull
    @ColumnInfo(name = "sku")
    public String sku;

    @ColumnInfo(name = "quantity")
    public int quantity;

    @ColumnInfo(name = "reorder_threshold")
    public int reorderThreshold;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;

    public ItemEntity(long userId, @Nullable Long categoryId, @NonNull String name,
                      @NonNull String sku, int quantity, int reorderThreshold, long updatedAt) {
        this.userId = userId;
        this.categoryId = categoryId;
        this.name = name;
        this.sku = sku;
        this.quantity = quantity;
        this.reorderThreshold = reorderThreshold;
        this.updatedAt = updatedAt;
    }
}
