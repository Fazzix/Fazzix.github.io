package com.fazz.abdurahiminventoryappprojecttwo.security;

import java.util.HashMap;
import java.util.Map;

/** Test double for {@link LoginThrottle.AttemptStore}. */
final class InMemoryAttemptStore implements LoginThrottle.AttemptStore {

    private final Map<String, Integer> failures = new HashMap<>();
    private final Map<String, Long> lockedUntil = new HashMap<>();

    @Override
    public int getFailures(String key) {
        Integer value = failures.get(key);
        return value == null ? 0 : value;
    }

    @Override
    public long getLockedUntil(String key) {
        Long value = lockedUntil.get(key);
        return value == null ? 0 : value;
    }

    @Override
    public void save(String key, int failureCount, long lockedUntilMillis) {
        failures.put(key, failureCount);
        lockedUntil.put(key, lockedUntilMillis);
    }

    @Override
    public void clear(String key) {
        failures.remove(key);
        lockedUntil.remove(key);
    }
}
