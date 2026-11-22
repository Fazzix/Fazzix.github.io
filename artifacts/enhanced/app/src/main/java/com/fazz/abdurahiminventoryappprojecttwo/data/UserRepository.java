package com.fazz.abdurahiminventoryappprojecttwo.data;

/**
 * Storage operations for user accounts. Implementations must be called off the main thread.
 */
public interface UserRepository {

    /** Returns true if an account with this username exists, ignoring letter case. */
    boolean usernameExists(String username);

    /**
     * Creates an account with a password hash (never plain text) and a default category.
     * Returns the new user id, or -1 when the insert failed.
     */
    long createUser(String username, String passwordHash);

    /** Returns the stored credential for this username (case-insensitive), or null if none exists. */
    StoredCredential findCredential(String username);

    /** Replaces the stored password hash for a user, used to upgrade legacy plain-text passwords. */
    void updatePasswordHash(int userId, String passwordHash);
}
