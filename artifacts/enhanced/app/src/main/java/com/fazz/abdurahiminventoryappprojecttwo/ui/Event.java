package com.fazz.abdurahiminventoryappprojecttwo.ui;

/**
 * Wraps a one-time UI event (a message or navigation) in LiveData so it is handled once and not
 * replayed when the screen is recreated after rotation.
 *
 * @param <T> event payload
 */
public final class Event<T> {

    private final T content;
    private boolean handled;

    public Event(T content) {
        this.content = content;
    }

    /** Returns the content the first time it is called and null afterward. */
    public T getContentIfNotHandled() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }
}
