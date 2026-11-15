package com.fazz.abdurahiminventoryappprojecttwo.security;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * {@link LoginThrottle.AttemptStore} saved in private SharedPreferences.
 */
public final class SharedPrefsAttemptStore implements LoginThrottle.AttemptStore {

    private static final String PREFS_NAME = "login_attempts";
    private static final String FAILURES_SUFFIX = ".failures";
    private static final String LOCKED_UNTIL_SUFFIX = ".lockedUntil";

    private final SharedPreferences preferences;

    public SharedPrefsAttemptStore(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public int getFailures(String key) {
        return preferences.getInt(key + FAILURES_SUFFIX, 0);
    }

    @Override
    public long getLockedUntil(String key) {
        return preferences.getLong(key + LOCKED_UNTIL_SUFFIX, 0L);
    }

    @Override
    public void save(String key, int failures, long lockedUntilMillis) {
        preferences.edit()
                .putInt(key + FAILURES_SUFFIX, failures)
                .putLong(key + LOCKED_UNTIL_SUFFIX, lockedUntilMillis)
                .apply();
    }

    @Override
    public void clear(String key) {
        preferences.edit()
                .remove(key + FAILURES_SUFFIX)
                .remove(key + LOCKED_UNTIL_SUFFIX)
                .apply();
    }
}
