package com.fazz.abdurahiminventoryappprojecttwo.data;

/**
 * A user's ID, canonical username, and stored password hash as read from the database.
 * Never shown in the UI.
 */
public final class StoredCredential {

    private final int userId;
    private final String username;
    private final String passwordHash;

    public StoredCredential(int userId, String username, String passwordHash) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
