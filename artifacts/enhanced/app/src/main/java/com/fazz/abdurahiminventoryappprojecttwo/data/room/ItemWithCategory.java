package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import androidx.room.ColumnInfo;
import androidx.room.Embedded;

/**
 * Join result used by list and report queries: an item plus its category name when present.
 */
public class ItemWithCategory {

    @Embedded
    public ItemEntity item;

    @ColumnInfo(name = "category_name")
    public String categoryName;
}
