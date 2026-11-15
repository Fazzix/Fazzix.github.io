package com.fazz.abdurahiminventoryappprojecttwo.validation;

import java.util.regex.Pattern;

/**
 * Every input rule in the app, in one place. Each method takes the raw text a user typed and
 * returns either a cleaned value or a {@link ValidationError}. The class has no Android
 * dependencies so it can be unit tested on the JVM.
 */
public final class InputValidator {

    public static final int USERNAME_MIN_LENGTH = 3;
    public static final int USERNAME_MAX_LENGTH = 30;
    public static final int PASSWORD_MIN_LENGTH = 8;
    public static final int PASSWORD_MAX_LENGTH = 64;
    public static final int ITEM_NAME_MAX_LENGTH = 50;
    public static final int QUANTITY_MAX = 1_000_000;

    private static final Pattern USERNAME_CHARACTERS = Pattern.compile("[A-Za-z0-9._-]+");
    private static final Pattern CONTROL_CHARACTERS = Pattern.compile("\\p{Cntrl}");
    private static final Pattern DIGITS = Pattern.compile("[0-9]+");
    private static final Pattern PHONE_SEPARATORS = Pattern.compile("[\\s().-]");
    private static final Pattern PHONE_NUMBER = Pattern.compile("\\+?[0-9]{7,15}");
    private static final Pattern REPEATED_SPACES = Pattern.compile("\\s+");
    private static final Pattern LEADING_ZEROS = Pattern.compile("^0+(?=[0-9])");

    /** Usernames: 3–30 letters, digits, periods, underscores, or hyphens; surrounding spaces removed. */
    public ValidationResult<String> validateUsername(String raw) {
        String username = raw == null ? "" : raw.trim();
        if (username.isEmpty()) {
            return ValidationResult.invalid(ValidationError.REQUIRED);
        }
        if (username.length() < USERNAME_MIN_LENGTH) {
            return ValidationResult.invalid(ValidationError.TOO_SHORT);
        }
        if (username.length() > USERNAME_MAX_LENGTH) {
            return ValidationResult.invalid(ValidationError.TOO_LONG);
        }
        if (!USERNAME_CHARACTERS.matcher(username).matches()) {
            return ValidationResult.invalid(ValidationError.INVALID_CHARACTERS);
        }
        return ValidationResult.valid(username);
    }

    /** Login only requires a username, so accounts created under older rules can still sign in. */
    public ValidationResult<String> validateLoginUsername(String raw) {
        String username = raw == null ? "" : raw.trim();
        if (username.isEmpty()) {
            return ValidationResult.invalid(ValidationError.REQUIRED);
        }
        return ValidationResult.valid(username);
    }

    /**
     * New passwords: 8–64 characters with at least one letter and one digit. The password is
     * never trimmed, because spaces the user typed are part of the secret.
     */
    public ValidationResult<String> validateNewPassword(String raw) {
        if (raw == null || raw.isEmpty()) {
            return ValidationResult.invalid(ValidationError.REQUIRED);
        }
        if (raw.length() < PASSWORD_MIN_LENGTH) {
            return ValidationResult.invalid(ValidationError.TOO_SHORT);
        }
        if (raw.length() > PASSWORD_MAX_LENGTH) {
            return ValidationResult.invalid(ValidationError.TOO_LONG);
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            hasLetter |= Character.isLetter(c);
            hasDigit |= Character.isDigit(c);
        }
        if (!hasLetter || !hasDigit) {
            return ValidationResult.invalid(ValidationError.WEAK_PASSWORD);
        }
        return ValidationResult.valid(raw);
    }

    /** Login only checks presence so older accounts with weaker passwords can still sign in. */
    public ValidationResult<String> validateLoginPassword(String raw) {
        if (raw == null || raw.isEmpty()) {
            return ValidationResult.invalid(ValidationError.REQUIRED);
        }
        if (raw.length() > PASSWORD_MAX_LENGTH) {
            return ValidationResult.invalid(ValidationError.TOO_LONG);
        }
        return ValidationResult.valid(raw);
    }

    /** Item names: 1–50 visible characters, inner whitespace collapsed to single spaces. */
    public ValidationResult<String> validateItemName(String raw) {
        String name = raw == null ? "" : REPEATED_SPACES.matcher(raw.trim()).replaceAll(" ");
        if (name.isEmpty()) {
            return ValidationResult.invalid(ValidationError.REQUIRED);
        }
        if (name.length() > ITEM_NAME_MAX_LENGTH) {
            return ValidationResult.invalid(ValidationError.TOO_LONG);
        }
        if (CONTROL_CHARACTERS.matcher(name).find()) {
            return ValidationResult.invalid(ValidationError.INVALID_CHARACTERS);
        }
        return ValidationResult.valid(name);
    }

    /** Quantities: a whole number from 0 to {@value #QUANTITY_MAX}. */
    public ValidationResult<Integer> validateQuantity(String raw) {
        return validateCount(raw);
    }

    /** Low-stock threshold: same range as a quantity. */
    public ValidationResult<Integer> validateThreshold(String raw) {
        return validateCount(raw);
    }

    /**
     * Alert phone numbers: optional leading +, then 7–15 digits (the E.164 limit). Spaces,
     * dashes, dots, and parentheses are removed. An empty value is valid and means SMS is off.
     */
    public ValidationResult<String> validatePhoneNumber(String raw) {
        String phone = raw == null ? "" : PHONE_SEPARATORS.matcher(raw.trim()).replaceAll("");
        if (phone.isEmpty()) {
            return ValidationResult.valid("");
        }
        if (!PHONE_NUMBER.matcher(phone).matches()) {
            return ValidationResult.invalid(ValidationError.INVALID_PHONE);
        }
        return ValidationResult.valid(phone);
    }

    private ValidationResult<Integer> validateCount(String raw) {
        String text = raw == null ? "" : raw.trim();
        if (text.isEmpty()) {
            return ValidationResult.invalid(ValidationError.REQUIRED);
        }
        if (!DIGITS.matcher(text).matches()) {
            return ValidationResult.invalid(ValidationError.NOT_A_NUMBER);
        }
        text = LEADING_ZEROS.matcher(text).replaceFirst("");
        // Checking length first avoids NumberFormatException on values too large for an int.
        if (text.length() > String.valueOf(QUANTITY_MAX).length()) {
            return ValidationResult.invalid(ValidationError.OUT_OF_RANGE);
        }
        int value = Integer.parseInt(text);
        if (value > QUANTITY_MAX) {
            return ValidationResult.invalid(ValidationError.OUT_OF_RANGE);
        }
        return ValidationResult.valid(value);
    }
}
