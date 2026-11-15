package com.fazz.abdurahiminventoryappprojecttwo.validation;

/**
 * Reasons a field can fail validation. The UI maps each value to a user-facing message.
 */
public enum ValidationError {
    REQUIRED,
    TOO_SHORT,
    TOO_LONG,
    INVALID_CHARACTERS,
    WEAK_PASSWORD,
    NOT_A_NUMBER,
    OUT_OF_RANGE,
    INVALID_PHONE
}
