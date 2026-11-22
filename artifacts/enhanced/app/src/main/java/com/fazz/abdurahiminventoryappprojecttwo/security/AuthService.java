package com.fazz.abdurahiminventoryappprojecttwo.security;

import com.fazz.abdurahiminventoryappprojecttwo.data.StoredCredential;
import com.fazz.abdurahiminventoryappprojecttwo.data.UserRepository;
import com.fazz.abdurahiminventoryappprojecttwo.validation.InputValidator;
import com.fazz.abdurahiminventoryappprojecttwo.validation.ValidationResult;

/**
 * Registration and login rules. Has no Android dependencies, so the full authentication flow is
 * unit tested on the JVM. Hashing is deliberately slow; call these methods off the main thread.
 */
public final class AuthService {

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final LoginThrottle throttle;
    private final InputValidator validator;
    private volatile String dummyHash;

    public AuthService(UserRepository users, PasswordHasher hasher, LoginThrottle throttle,
                       InputValidator validator) {
        this.users = users;
        this.hasher = hasher;
        this.throttle = throttle;
        this.validator = validator;
    }

    public AuthResult register(String rawUsername, String password) {
        ValidationResult<String> username = validator.validateUsername(rawUsername);
        ValidationResult<String> checkedPassword = validator.validateNewPassword(password);
        if (!username.isValid() || !checkedPassword.isValid()) {
            return AuthResult.invalidInput(username.getError(), checkedPassword.getError());
        }
        if (users.usernameExists(username.getValue())) {
            return AuthResult.of(AuthResult.Status.USERNAME_TAKEN);
        }
        long userId = users.createUser(username.getValue(), hasher.hash(checkedPassword.getValue()));
        return userId > 0
                ? AuthResult.success((int) userId, username.getValue())
                : AuthResult.of(AuthResult.Status.ERROR);
    }

    public AuthResult login(String rawUsername, String password) {
        ValidationResult<String> username = validator.validateLoginUsername(rawUsername);
        ValidationResult<String> checkedPassword = validator.validateLoginPassword(password);
        if (!username.isValid() || !checkedPassword.isValid()) {
            return AuthResult.invalidInput(username.getError(), checkedPassword.getError());
        }

        long lockRemaining = throttle.remainingLockMillis(username.getValue());
        if (lockRemaining > 0) {
            return AuthResult.locked(lockRemaining);
        }

        StoredCredential credential = users.findCredential(username.getValue());
        boolean matches;
        if (credential == null) {
            // Hash anyway so an unknown username takes as long as a wrong password,
            // which keeps response timing from revealing which usernames exist.
            hasher.verify(checkedPassword.getValue(), getDummyHash());
            matches = false;
        } else {
            matches = hasher.verify(checkedPassword.getValue(), credential.getPasswordHash());
        }

        if (!matches) {
            boolean nowLocked = throttle.recordFailure(username.getValue());
            return nowLocked
                    ? AuthResult.locked(LoginThrottle.LOCKOUT_MILLIS)
                    : AuthResult.of(AuthResult.Status.INVALID_CREDENTIALS);
        }

        throttle.reset(username.getValue());
        if (hasher.needsRehash(credential.getPasswordHash())) {
            users.updatePasswordHash(credential.getUserId(), hasher.hash(checkedPassword.getValue()));
        }
        return AuthResult.success(credential.getUserId(), credential.getUsername());
    }

    private String getDummyHash() {
        String hash = dummyHash;
        if (hash == null) {
            hash = hasher.hash("not-a-real-password-0");
            dummyHash = hash;
        }
        return hash;
    }
}
