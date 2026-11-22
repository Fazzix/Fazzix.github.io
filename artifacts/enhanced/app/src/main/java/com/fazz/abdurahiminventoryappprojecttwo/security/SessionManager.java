package com.fazz.abdurahiminventoryappprojecttwo.security;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.function.LongSupplier;

/**
 * Tracks who is signed in. A session ends on logout or after
 * {@link #INACTIVITY_TIMEOUT_MILLIS} without activity, so an unattended device does not stay
 * signed in indefinitely.
 */
public final class SessionManager {

    public static final long INACTIVITY_TIMEOUT_MILLIS = 30 * 60 * 1000L;

    private static final String PREFS_NAME = "session";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_LAST_ACTIVE = "lastActive";
    private static final int NO_USER = -1;

    private final SharedPreferences preferences;
    private final LongSupplier clock;

    public SessionManager(Context context, LongSupplier clock) {
        this.preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        this.clock = clock;
    }

    public void start(int userId, String username) {
        preferences.edit()
                .putInt(KEY_USER_ID, userId)
                .putString(KEY_USERNAME, username)
                .putLong(KEY_LAST_ACTIVE, clock.getAsLong())
                .apply();
    }

    /** True if a user is signed in and the session has not timed out. Ends expired sessions. */
    public boolean isActive() {
        if (preferences.getInt(KEY_USER_ID, NO_USER) == NO_USER) {
            return false;
        }
        long idle = clock.getAsLong() - preferences.getLong(KEY_LAST_ACTIVE, 0L);
        if (idle > INACTIVITY_TIMEOUT_MILLIS) {
            end();
            return false;
        }
        return true;
    }

    /** Extends the session; called whenever a signed-in screen is shown. */
    public void touch() {
        preferences.edit().putLong(KEY_LAST_ACTIVE, clock.getAsLong()).apply();
    }

    public String getUsername() {
        return preferences.getString(KEY_USERNAME, "");
    }

    /**
     * Signed-in user primary key, or {@link #NO_USER} when nobody is signed in. Inventory queries
     * use this value so one account cannot read another account's rows.
     */
    public int getUserId() {
        return preferences.getInt(KEY_USER_ID, NO_USER);
    }

    public void end() {
        preferences.edit().clear().apply();
    }
}

