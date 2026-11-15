package com.fazz.abdurahiminventoryappprojecttwo.validation;

/**
 * Either a cleaned, ready-to-use value or the reason the raw input was rejected.
 *
 * @param <T> type of the cleaned value
 */
public final class ValidationResult<T> {

    private final T value;
    private final ValidationError error;

    private ValidationResult(T value, ValidationError error) {
        this.value = value;
        this.error = error;
    }

    public static <T> ValidationResult<T> valid(T value) {
        return new ValidationResult<>(value, null);
    }

    public static <T> ValidationResult<T> invalid(ValidationError error) {
        return new ValidationResult<>(null, error);
    }

    public boolean isValid() {
        return error == null;
    }

    /** The cleaned value; only meaningful when {@link #isValid()} is true. */
    public T getValue() {
        return value;
    }

    /** The rejection reason, or null when the input is valid. */
    public ValidationError getError() {
        return error;
    }
}
