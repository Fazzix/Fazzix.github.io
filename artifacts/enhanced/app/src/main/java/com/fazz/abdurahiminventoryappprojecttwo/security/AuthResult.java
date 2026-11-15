package com.fazz.abdurahiminventoryappprojecttwo.security;

import com.fazz.abdurahiminventoryappprojecttwo.validation.ValidationError;

/**
 * Outcome of a login or registration attempt.
 */
public final class AuthResult {

    public enum Status {
        SUCCESS,
        INVALID_INPUT,
        USERNAME_TAKEN,
        INVALID_CREDENTIALS,
        LOCKED,
        ERROR
    }

    private final Status status;
    private final int userId;
    private final String username;
    private final ValidationError usernameError;
    private final ValidationError passwordError;
    private final long lockRemainingMillis;

    private AuthResult(Status status, int userId, String username, ValidationError usernameError,
                       ValidationError passwordError, long lockRemainingMillis) {
        this.status = status;
        this.userId = userId;
        this.username = username;
        this.usernameError = usernameError;
        this.passwordError = passwordError;
        this.lockRemainingMillis = lockRemainingMillis;
    }

    public static AuthResult success(int userId, String username) {
        return new AuthResult(Status.SUCCESS, userId, username, null, null, 0);
    }

    public static AuthResult invalidInput(ValidationError usernameError, ValidationError passwordError) {
        return new AuthResult(Status.INVALID_INPUT, -1, null, usernameError, passwordError, 0);
    }

    public static AuthResult locked(long remainingMillis) {
        return new AuthResult(Status.LOCKED, -1, null, null, null, remainingMillis);
    }

    public static AuthResult of(Status status) {
        return new AuthResult(status, -1, null, null, null, 0);
    }

    public Status getStatus() {
        return status;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public ValidationError getUsernameError() {
        return usernameError;
    }

    public ValidationError getPasswordError() {
        return passwordError;
    }

    public long getLockRemainingMillis() {
        return lockRemainingMillis;
    }
}
