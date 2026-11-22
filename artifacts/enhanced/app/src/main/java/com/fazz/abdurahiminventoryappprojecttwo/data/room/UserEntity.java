package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Account row for schema version 2.
 *
 * <p>{@code passwordHash} stores the full PBKDF2 string from
 * {@link com.fazz.abdurahiminventoryappprojecttwo.security.PasswordHasher} (algorithm, iterations,
 * salt, and hash). Plain-text values from version 1 are upgraded on the next successful login.</p>
 */
@Entity(
        tableName = "users",
        indices = {
                @Index(value = "username", unique = true)
        }
)
public class UserEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "username")
    public String username;

    @NonNull
    @ColumnInfo(name = "password_hash")
    public String passwordHash;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public UserEntity(@NonNull String username, @NonNull String passwordHash, long createdAt) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }
}
