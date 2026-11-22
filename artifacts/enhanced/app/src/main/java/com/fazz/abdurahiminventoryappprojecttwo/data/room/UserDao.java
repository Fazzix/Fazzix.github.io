package com.fazz.abdurahiminventoryappprojecttwo.data.room;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

/**
 * Account queries. Username lookups stay case-insensitive so "Clerk" and "clerk" collide.
 */
@Dao
public interface UserDao {

    @Insert
    long insert(UserEntity user);

    @Query("SELECT COUNT(*) FROM users WHERE username = :username COLLATE NOCASE")
    int countByUsername(String username);

    @Query("SELECT * FROM users WHERE username = :username COLLATE NOCASE LIMIT 1")
    UserEntity findByUsername(String username);

    @Query("UPDATE users SET password_hash = :passwordHash WHERE id = :userId")
    void updatePasswordHash(long userId, String passwordHash);

    @Query("SELECT id FROM users ORDER BY id ASC LIMIT 1")
    Long findFirstUserId();
}
