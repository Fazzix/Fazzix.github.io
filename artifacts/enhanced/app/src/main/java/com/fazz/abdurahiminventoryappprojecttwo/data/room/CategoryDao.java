package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/** Category CRUD scoped to a single owner. */
@Dao
public interface CategoryDao {

    @Insert
    long insert(CategoryEntity category);

    @Query("SELECT * FROM categories WHERE user_id = :userId ORDER BY name COLLATE NOCASE ASC")
    List<CategoryEntity> getForUser(long userId);

    @Query("SELECT id FROM categories WHERE user_id = :userId AND name = :name COLLATE NOCASE LIMIT 1")
    Long findIdByName(long userId, String name);
}
