package com.fazz.abdurahiminventoryappprojecttwo.data;

import com.fazz.abdurahiminventoryappprojecttwo.data.room.CategoryEntity;
import com.fazz.abdurahiminventoryappprojecttwo.data.room.InventoryRoomDatabase;
import com.fazz.abdurahiminventoryappprojecttwo.data.room.UserDao;
import com.fazz.abdurahiminventoryappprojecttwo.data.room.UserEntity;

/**
 * Room-backed {@link UserRepository}. Creating a user also inserts a default category so new
 * accounts can file items immediately without a separate setup step.
 */
public final class RoomUserRepository implements UserRepository {

    private final InventoryRoomDatabase database;
    private final UserDao userDao;

    public RoomUserRepository(InventoryRoomDatabase database) {
        this.database = database;
        this.userDao = database.userDao();
    }

    @Override
    public boolean usernameExists(String username) {
        return userDao.countByUsername(username) > 0;
    }

    @Override
    public long createUser(String username, String passwordHash) {
        final long[] createdId = {-1L};
        database.runInTransaction(() -> {
            long userId = userDao.insert(new UserEntity(username, passwordHash, System.currentTimeMillis()));
            if (userId > 0) {
                database.categoryDao().insert(new CategoryEntity(userId, "Uncategorized"));
                createdId[0] = userId;
            }
        });
        return createdId[0];
    }

    @Override
    public StoredCredential findCredential(String username) {
        UserEntity user = userDao.findByUsername(username);
        if (user == null) {
            return null;
        }
        return new StoredCredential((int) user.id, user.username, user.passwordHash);
    }

    @Override
    public void updatePasswordHash(int userId, String passwordHash) {
        userDao.updatePasswordHash(userId, passwordHash);
    }
}
