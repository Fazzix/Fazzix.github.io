package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.content.Context;

import com.fazz.abdurahiminventoryappprojecttwo.R;
import com.fazz.abdurahiminventoryappprojecttwo.validation.InputValidator;
import com.fazz.abdurahiminventoryappprojecttwo.validation.ValidationError;

/**
 * Turns a {@link ValidationError} into the message shown next to the field that failed.
 */
final class ValidationMessages {

    enum Field {
        USERNAME,
        PASSWORD,
        ITEM_NAME,
        QUANTITY,
        THRESHOLD,
        PHONE
    }

    private ValidationMessages() {
    }

    /** Returns the message for the error, or null when there is no error. */
    static String forError(Context context, ValidationError error, Field field) {
        if (error == null) {
            return null;
        }
        switch (error) {
            case REQUIRED:
                return context.getString(R.string.error_required);
            case TOO_SHORT:
                int min = field == Field.USERNAME
                        ? InputValidator.USERNAME_MIN_LENGTH
                        : InputValidator.PASSWORD_MIN_LENGTH;
                return context.getString(R.string.error_too_short, min);
            case TOO_LONG:
                return context.getString(R.string.error_too_long, maxLength(field));
            case INVALID_CHARACTERS:
                return context.getString(field == Field.USERNAME
                        ? R.string.error_username_characters
                        : R.string.error_item_name_characters);
            case WEAK_PASSWORD:
                return context.getString(R.string.error_weak_password);
            case NOT_A_NUMBER:
                return context.getString(R.string.error_not_a_number);
            case OUT_OF_RANGE:
                return context.getString(R.string.error_out_of_range, InputValidator.QUANTITY_MAX);
            case INVALID_PHONE:
                return context.getString(R.string.error_invalid_phone);
            default:
                return context.getString(R.string.error_generic_field);
        }
    }

    private static int maxLength(Field field) {
        switch (field) {
            case USERNAME:
                return InputValidator.USERNAME_MAX_LENGTH;
            case PASSWORD:
                return InputValidator.PASSWORD_MAX_LENGTH;
            default:
                return InputValidator.ITEM_NAME_MAX_LENGTH;
        }
    }
}
