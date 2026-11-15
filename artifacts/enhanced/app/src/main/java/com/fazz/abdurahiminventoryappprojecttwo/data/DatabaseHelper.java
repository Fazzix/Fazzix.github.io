package com.fazz.abdurahiminventoryappprojecttwo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLite access for users and inventory. Only the repository classes use this helper.
 *
 * <p>The users.password column now stores a PBKDF2 hash string produced by
 * {@link com.fazz.abdurahiminventoryappprojecttwo.security.PasswordHasher}, never a plain-text
 * password. Accounts created before hashing are upgraded the next time the user logs in.</p>
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "InventoryTracker.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_USERS = "users";
    private static final String USER_ID = "id";
    private static final String USERNAME = "username";
    private static final String PASSWORD = "password";

    private static final String TABLE_INVENTORY = "inventory";
    private static final String ITEM_ID = "id";
    private static final String ITEM_NAME = "itemName";
    private static final String QUANTITY = "quantity";

    public DatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " ("
                + USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + USERNAME + " TEXT UNIQUE NOT NULL, "
                + PASSWORD + " TEXT NOT NULL)";

        String createInventoryTable = "CREATE TABLE " + TABLE_INVENTORY + " ("
                + ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + ITEM_NAME + " TEXT NOT NULL, "
                + QUANTITY + " INTEGER NOT NULL)";

        db.execSQL(createUsersTable);
        db.execSQL(createInventoryTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVENTORY);
        onCreate(db);
    }

    public boolean addUser(String username, String passwordHash) {
        ContentValues values = new ContentValues();
        values.put(USERNAME, username);
        values.put(PASSWORD, passwordHash);
        return getWritableDatabase().insert(TABLE_USERS, null, values) != -1;
    }

    public boolean userExists(String username) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_USERS,
                new String[]{USER_ID},
                USERNAME + " = ? COLLATE NOCASE",
                new String[]{username},
                null,
                null,
                null
        )) {
            return cursor.getCount() > 0;
        }
    }

    public StoredCredential findCredential(String username) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_USERS,
                new String[]{USER_ID, USERNAME, PASSWORD},
                USERNAME + " = ? COLLATE NOCASE",
                new String[]{username},
                null,
                null,
                null,
                "1"
        )) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return new StoredCredential(
                    cursor.getInt(cursor.getColumnIndexOrThrow(USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(USERNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(PASSWORD))
            );
        }
    }

    public void updatePasswordHash(int userId, String passwordHash) {
        ContentValues values = new ContentValues();
        values.put(PASSWORD, passwordHash);
        getWritableDatabase().update(
                TABLE_USERS,
                values,
                USER_ID + " = ?",
                new String[]{String.valueOf(userId)}
        );
    }

    public boolean addInventoryItem(String itemName, int quantity) {
        ContentValues values = new ContentValues();
        values.put(ITEM_NAME, itemName);
        values.put(QUANTITY, quantity);
        return getWritableDatabase().insert(TABLE_INVENTORY, null, values) != -1;
    }

    public List<InventoryItem> getAllInventoryItems() {
        List<InventoryItem> items = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_INVENTORY,
                null,
                null,
                null,
                null,
                null,
                ITEM_NAME + " COLLATE NOCASE ASC"
        )) {
            int idColumn = cursor.getColumnIndexOrThrow(ITEM_ID);
            int nameColumn = cursor.getColumnIndexOrThrow(ITEM_NAME);
            int quantityColumn = cursor.getColumnIndexOrThrow(QUANTITY);
            while (cursor.moveToNext()) {
                items.add(new InventoryItem(
                        cursor.getInt(idColumn),
                        cursor.getString(nameColumn),
                        cursor.getInt(quantityColumn)
                ));
            }
        }
        return items;
    }

    public boolean updateInventoryItem(int id, String itemName, int quantity) {
        ContentValues values = new ContentValues();
        values.put(ITEM_NAME, itemName);
        values.put(QUANTITY, quantity);
        int rowsUpdated = getWritableDatabase().update(
                TABLE_INVENTORY,
                values,
                ITEM_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
        return rowsUpdated > 0;
    }

    public boolean deleteInventoryItem(int id) {
        int rowsDeleted = getWritableDatabase().delete(
                TABLE_INVENTORY,
                ITEM_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
        return rowsDeleted > 0;
    }
}
