package com.fazz.abdurahiminventoryappprojecttwo.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class LoginThrottleTest {

    private InMemoryAttemptStore store;
    private long now;
    private LoginThrottle throttle;

    @Before
    public void setUp() {
        store = new InMemoryAttemptStore();
        now = 1_000_000L;
        throttle = new LoginThrottle(store, () -> now);
    }

    @Test
    public void locksAfterMaxFailures() {
        for (int i = 1; i < LoginThrottle.MAX_FAILURES; i++) {
            assertFalse(throttle.recordFailure("admin"));
            assertEquals(0, throttle.remainingLockMillis("admin"));
        }
        assertTrue(throttle.recordFailure("admin"));
        assertEquals(LoginThrottle.LOCKOUT_MILLIS, throttle.remainingLockMillis("admin"));
    }

    @Test
    public void lockExpiresAfterLockoutPeriod() {
        lockOut("admin");
        now += LoginThrottle.LOCKOUT_MILLIS - 1;
        assertEquals(1, throttle.remainingLockMillis("admin"));
        now += 1;
        assertEquals(0, throttle.remainingLockMillis("admin"));
        assertFalse("failure count restarts after the lock ends", throttle.recordFailure("admin"));
    }

    @Test
    public void usernameKeyIgnoresCaseAndSpaces() {
        lockOut("Admin");
        assertTrue(throttle.remainingLockMillis(" admin ") > 0);
    }

    @Test
    public void accountsAreTrackedSeparately() {
        lockOut("admin");
        assertEquals(0, throttle.remainingLockMillis("clerk"));
    }

    @Test
    public void resetClearsFailures() {
        for (int i = 1; i < LoginThrottle.MAX_FAILURES; i++) {
            throttle.recordFailure("admin");
        }
        throttle.reset("admin");
        assertFalse(throttle.recordFailure("admin"));
    }

    private void lockOut(String username) {
        for (int i = 0; i < LoginThrottle.MAX_FAILURES; i++) {
            throttle.recordFailure(username);
        }
    }
}
