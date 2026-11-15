package com.fazz.abdurahiminventoryappprojecttwo.data;

/**
 * {@link UserRepository} backed by the app's SQLite database.
 */
public final class SqliteUserRepository implements UserRepository {

    private final DatabaseHelper databaseHelper;

    public SqliteUserRepository(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    @Override
    public boolean usernameExists(String username) {
        return databaseHelper.userExists(username);
    }

    @Override
    public boolean createUser(String username, String passwordHash) {
        return databaseHelper.addUser(username, passwordHash);
    }

    @Override
    public StoredCredential findCredential(String username) {
        return databaseHelper.findCredential(username);
    }

    @Override
    public void updatePasswordHash(int userId, String passwordHash) {
        databaseHelper.updatePasswordHash(userId, passwordHash);
    }
}
