package com.fazz.abdurahiminventoryappprojecttwo.security;

import java.util.Locale;
import java.util.function.LongSupplier;

/**
 * Locks an account for a fixed period after too many failed logins, which slows down
 * password-guessing attacks. State is kept in an {@link AttemptStore} so a lockout survives
 * closing and reopening the app.
 */
public final class LoginThrottle {

    public static final int MAX_FAILURES = 5;
    public static final long LOCKOUT_MILLIS = 5 * 60 * 1000L;

    /** Persistence for failure counts and lockout end times, keyed by normalized username. */
    public interface AttemptStore {
        int getFailures(String key);

        long getLockedUntil(String key);

        void save(String key, int failures, long lockedUntilMillis);

        void clear(String key);
    }

    private final AttemptStore store;
    private final LongSupplier clock;

    public LoginThrottle(AttemptStore store, LongSupplier clock) {
        this.store = store;
        this.clock = clock;
    }

    /** Milliseconds until this username may try again, or 0 if it is not locked. */
    public synchronized long remainingLockMillis(String username) {
        String key = key(username);
        long lockedUntil = store.getLockedUntil(key);
        long now = clock.getAsLong();
        if (lockedUntil == 0) {
            return 0;
        }
        if (now >= lockedUntil) {
            store.clear(key);
            return 0;
        }
        return lockedUntil - now;
    }

    /** Records a failed attempt and returns true if this failure locked the account. */
    public synchronized boolean recordFailure(String username) {
        String key = key(username);
        int failures = store.getFailures(key) + 1;
        if (failures >= MAX_FAILURES) {
            store.save(key, 0, clock.getAsLong() + LOCKOUT_MILLIS);
            return true;
        }
        store.save(key, failures, 0);
        return false;
    }

    /** Clears failures after a successful login. */
    public synchronized void reset(String username) {
        store.clear(key(username));
    }

    private static String key(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
