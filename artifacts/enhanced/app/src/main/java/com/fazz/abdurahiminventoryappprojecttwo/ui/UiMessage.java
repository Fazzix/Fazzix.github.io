package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.content.Context;

import androidx.annotation.PluralsRes;
import androidx.annotation.StringRes;

/**
 * A string or plurals resource plus format arguments, so ViewModels can describe a message
 * without holding a Context.
 */
public final class UiMessage {

    private static final int NOT_PLURAL = -1;

    private final int resId;
    private final int quantity;
    private final Object[] args;

    public UiMessage(@StringRes int resId, Object... args) {
        this(resId, NOT_PLURAL, args);
    }

    private UiMessage(int resId, int quantity, Object[] args) {
        this.resId = resId;
        this.quantity = quantity;
        this.args = args;
    }

    public static UiMessage plural(@PluralsRes int resId, int quantity, Object... args) {
        return new UiMessage(resId, quantity, args);
    }

    public String resolve(Context context) {
        if (quantity == NOT_PLURAL) {
            return context.getString(resId, args);
        }
        return context.getResources().getQuantityString(resId, quantity, args);
    }
}
