package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Per-user category used to group inventory items for reporting.
 *
 * <p>Foreign key {@code ON DELETE CASCADE} removes a user's categories if the account is deleted,
 * so orphaned category rows cannot linger.</p>
 */
@Entity(
        tableName = "categories",
        foreignKeys = {
                @ForeignKey(
                        entity = UserEntity.class,
                        parentColumns = "id",
                        childColumns = "user_id",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = "user_id"),
                @Index(value = {"user_id", "name"}, unique = true)
        }
)
public class CategoryEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "user_id")
    public long userId;

    @NonNull
    @ColumnInfo(name = "name")
    public String name;

    public CategoryEntity(long userId, @NonNull String name) {
        this.userId = userId;
        this.name = name;
    }
}
