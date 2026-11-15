package com.fazz.abdurahiminventoryappprojecttwo.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.fazz.abdurahiminventoryappprojecttwo.data.StoredCredential;
import com.fazz.abdurahiminventoryappprojecttwo.data.UserRepository;
import com.fazz.abdurahiminventoryappprojecttwo.validation.InputValidator;
import com.fazz.abdurahiminventoryappprojecttwo.validation.ValidationError;

import org.junit.Before;
import org.junit.Test;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AuthServiceTest {

    private FakeUserRepository users;
    private PasswordHasher hasher;
    private long now;
    private AuthService authService;

    @Before
    public void setUp() {
        users = new FakeUserRepository();
        hasher = new PasswordHasher(1_000, new SecureRandom());
        now = 0L;
        LoginThrottle throttle = new LoginThrottle(new InMemoryAttemptStore(), () -> now);
        authService = new AuthService(users, hasher, throttle, new InputValidator());
    }

    @Test
    public void register_storesAHashNotThePassword() {
        AuthResult result = authService.register("clerk", "shelves42");
        assertEquals(AuthResult.Status.SUCCESS, result.getStatus());

        String stored = users.findCredential("clerk").getPasswordHash();
        assertNotEquals("shelves42", stored);
        assertTrue(hasher.verify("shelves42", stored));
    }

    @Test
    public void register_rejectsDuplicateUsernameIgnoringCase() {
        authService.register("clerk", "shelves42");
        assertEquals(AuthResult.Status.USERNAME_TAKEN, authService.register("CLERK", "shelves43").getStatus());
    }

    @Test
    public void register_reportsFieldErrors() {
        AuthResult result = authService.register("a", "short");
        assertEquals(AuthResult.Status.INVALID_INPUT, result.getStatus());
        assertEquals(ValidationError.TOO_SHORT, result.getUsernameError());
        assertEquals(ValidationError.TOO_SHORT, result.getPasswordError());
        assertTrue(users.rows.isEmpty());
    }

    @Test
    public void login_succeedsWithCorrectPassword() {
        authService.register("clerk", "shelves42");
        AuthResult result = authService.login(" clerk ", "shelves42");
        assertEquals(AuthResult.Status.SUCCESS, result.getStatus());
        assertEquals("clerk", result.getUsername());
    }

    @Test
    public void login_unknownUserAndWrongPasswordLookTheSame() {
        authService.register("clerk", "shelves42");
        assertEquals(AuthResult.Status.INVALID_CREDENTIALS, authService.login("clerk", "wrong123").getStatus());
        assertEquals(AuthResult.Status.INVALID_CREDENTIALS, authService.login("ghost", "wrong123").getStatus());
    }

    @Test
    public void login_locksAfterRepeatedFailuresEvenWithCorrectPassword() {
        authService.register("clerk", "shelves42");
        AuthResult last = null;
        for (int i = 0; i < LoginThrottle.MAX_FAILURES; i++) {
            last = authService.login("clerk", "wrong123");
        }
        assertEquals(AuthResult.Status.LOCKED, last.getStatus());
        assertEquals(AuthResult.Status.LOCKED, authService.login("clerk", "shelves42").getStatus());

        now += LoginThrottle.LOCKOUT_MILLIS;
        assertEquals(AuthResult.Status.SUCCESS, authService.login("clerk", "shelves42").getStatus());
    }

    @Test
    public void login_upgradesLegacyPlainTextPassword() {
        users.rows.add(new StoredCredential(7, "olduser", "plainpass"));

        AuthResult result = authService.login("olduser", "plainpass");
        assertEquals(AuthResult.Status.SUCCESS, result.getStatus());

        String upgraded = users.findCredential("olduser").getPasswordHash();
        assertNotEquals("plainpass", upgraded);
        assertFalse(hasher.needsRehash(upgraded));
        assertEquals(AuthResult.Status.SUCCESS, authService.login("olduser", "plainpass").getStatus());
    }

    private static final class FakeUserRepository implements UserRepository {

        final List<StoredCredential> rows = new ArrayList<>();

        @Override
        public boolean usernameExists(String username) {
            return findCredential(username) != null;
        }

        @Override
        public boolean createUser(String username, String passwordHash) {
            rows.add(new StoredCredential(rows.size() + 1, username, passwordHash));
            return true;
        }

        @Override
        public StoredCredential findCredential(String username) {
            for (StoredCredential row : rows) {
                if (row.getUsername().toLowerCase(Locale.ROOT).equals(username.toLowerCase(Locale.ROOT))) {
                    return row;
                }
            }
            return null;
        }

        @Override
        public void updatePasswordHash(int userId, String passwordHash) {
            for (int i = 0; i < rows.size(); i++) {
                StoredCredential row = rows.get(i);
                if (row.getUserId() == userId) {
                    rows.set(i, new StoredCredential(userId, row.getUsername(), passwordHash));
                }
            }
        }
    }
}
