package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

/**
 * Non-destructive upgrade from the original SQLiteOpenHelper schema (version 1) to the Room
 * schema (version 2).
 *
 * <p>Version 1 had only {@code users(id, username, password)} and
 * {@code inventory(id, itemName, quantity)} with no ownership and a destructive
 * {@code onUpgrade}. This migration keeps every account and item, assigns legacy inventory to the
 * first user (or leaves it empty when no users exist), and adds foreign keys, CHECK constraints,
 * and indexes inside one transaction provided by Room.</p>
 */
public final class InventoryMigrations {

    private InventoryMigrations() {
    }

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            // Foreign keys must be on before creating referencing tables.
            db.execSQL("PRAGMA foreign_keys=ON");

            db.execSQL("CREATE TABLE IF NOT EXISTS users_new ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "username TEXT NOT NULL, "
                    + "password_hash TEXT NOT NULL, "
                    + "created_at INTEGER NOT NULL)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_users_username "
                    + "ON users_new (username)");

            // Preserve existing accounts. password may already be a PBKDF2 string from Enhancement One.
            db.execSQL("INSERT INTO users_new (id, username, password_hash, created_at) "
                    + "SELECT id, username, password, "
                    + "CAST(strftime('%s','now') AS INTEGER) * 1000 FROM users");

            db.execSQL("CREATE TABLE IF NOT EXISTS categories ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "user_id INTEGER NOT NULL, "
                    + "name TEXT NOT NULL, "
                    + "FOREIGN KEY(user_id) REFERENCES users_new(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_categories_user_id ON categories (user_id)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_categories_user_id_name "
                    + "ON categories (user_id, name)");

            db.execSQL("CREATE TABLE IF NOT EXISTS items ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "user_id INTEGER NOT NULL, "
                    + "category_id INTEGER, "
                    + "name TEXT NOT NULL, "
                    + "sku TEXT NOT NULL, "
                    + "quantity INTEGER NOT NULL CHECK(quantity >= 0), "
                    + "reorder_threshold INTEGER NOT NULL CHECK(reorder_threshold >= 0), "
                    + "updated_at INTEGER NOT NULL, "
                    + "FOREIGN KEY(user_id) REFERENCES users_new(id) ON UPDATE NO ACTION ON DELETE CASCADE, "
                    + "FOREIGN KEY(category_id) REFERENCES categories(id) ON UPDATE NO ACTION ON DELETE SET NULL)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_items_user_id ON items (user_id)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_items_category_id ON items (category_id)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_items_user_id_name ON items (user_id, name)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_items_user_id_quantity "
                    + "ON items (user_id, quantity)");

            db.execSQL("CREATE TABLE IF NOT EXISTS stock_movements ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "item_id INTEGER NOT NULL, "
                    + "user_id INTEGER NOT NULL, "
                    + "delta INTEGER NOT NULL, "
                    + "reason TEXT NOT NULL, "
                    + "created_at INTEGER NOT NULL, "
                    + "FOREIGN KEY(item_id) REFERENCES items(id) ON UPDATE NO ACTION ON DELETE CASCADE, "
                    + "FOREIGN KEY(user_id) REFERENCES users_new(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_item_id "
                    + "ON stock_movements (item_id)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_user_id "
                    + "ON stock_movements (user_id)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_stock_movements_created_at "
                    + "ON stock_movements (created_at)");

            // Seed one default category per migrated user for reporting.
            db.execSQL("INSERT INTO categories (user_id, name) "
                    + "SELECT id, 'Uncategorized' FROM users_new");

            // Attach legacy shared inventory to the first account when one exists.
            db.execSQL("INSERT INTO items (user_id, category_id, name, sku, quantity, "
                    + "reorder_threshold, updated_at) "
                    + "SELECT "
                    + "(SELECT id FROM users_new ORDER BY id ASC LIMIT 1), "
                    + "(SELECT categories.id FROM categories "
                    + " WHERE categories.user_id = (SELECT id FROM users_new ORDER BY id ASC LIMIT 1) "
                    + " AND categories.name = 'Uncategorized' LIMIT 1), "
                    + "itemName, '', CASE WHEN quantity < 0 THEN 0 ELSE quantity END, 0, "
                    + "CAST(strftime('%s','now') AS INTEGER) * 1000 "
                    + "FROM inventory "
                    + "WHERE (SELECT COUNT(*) FROM users_new) > 0");

            db.execSQL("DROP TABLE IF EXISTS inventory");
            db.execSQL("DROP TABLE IF EXISTS users");
            db.execSQL("ALTER TABLE users_new RENAME TO users");
        }
    };
}
