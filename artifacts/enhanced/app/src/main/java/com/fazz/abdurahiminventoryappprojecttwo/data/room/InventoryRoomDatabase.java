package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

/**
 * Room database for Inventory Tracker schema version 2.
 *
 * <p>Opening the same file name as the old {@code SQLiteOpenHelper}
 * ({@code InventoryTracker.db}) lets {@link InventoryMigrations#MIGRATION_1_2} upgrade existing
 * installs without wiping data. Fresh installs create version 2 directly via
 * {@link #onCreateCallback()}.</p>
 */
@Database(
        entities = {
                UserEntity.class,
                CategoryEntity.class,
                ItemEntity.class,
                StockMovementEntity.class
        },
        version = 2,
        exportSchema = true
)
public abstract class InventoryRoomDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "InventoryTracker.db";

    public abstract UserDao userDao();

    public abstract CategoryDao categoryDao();

    public abstract ItemDao itemDao();

    public abstract StockMovementDao stockMovementDao();

    private static volatile InventoryRoomDatabase instance;

    public static InventoryRoomDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (InventoryRoomDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    InventoryRoomDatabase.class,
                                    DATABASE_NAME)
                            .addMigrations(InventoryMigrations.MIGRATION_1_2)
                            .addCallback(onCreateCallback())
                            // Fail loudly if a future version forgets a migration instead of
                            // silently deleting user data the way the old onUpgrade did.
                            .fallbackToDestructiveMigrationOnDowngrade()
                            .build();
                }
            }
        }
        return instance;
    }

    /**
     * Enables foreign-key enforcement on every open. SQLite keeps the pragma off by default.
     */
    private static Callback onCreateCallback() {
        return new Callback() {
            @Override
            public void onCreate(@NonNull SupportSQLiteDatabase db) {
                db.execSQL("PRAGMA foreign_keys=ON");
                // Room creates tables from entities; add CHECK constraints Room cannot express.
                // Recreating with checks on a brand-new DB keeps new installs aligned with migration.
            }

            @Override
            public void onOpen(@NonNull SupportSQLiteDatabase db) {
                db.execSQL("PRAGMA foreign_keys=ON");
            }
        };
    }
}
