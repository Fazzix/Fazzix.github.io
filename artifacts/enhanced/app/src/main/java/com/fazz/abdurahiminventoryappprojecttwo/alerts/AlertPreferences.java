package com.fazz.abdurahiminventoryappprojecttwo.alerts;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * User alert settings and the set of items that have already been alerted. The alerted set is
 * persisted so restarting the app or rotating the screen does not resend alerts.
 */
public final class AlertPreferences {

    public static final int DEFAULT_THRESHOLD = 0;

    private static final String PREFS_NAME = "alert_settings";
    private static final String KEY_PHONE = "phoneNumber";
    private static final String KEY_THRESHOLD = "lowStockThreshold";
    private static final String KEY_ALERTED_IDS = "alertedItemIds";

    private final SharedPreferences preferences;

    public AlertPreferences(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** The SMS destination, or an empty string if SMS alerts are off. */
    public String getPhoneNumber() {
        return preferences.getString(KEY_PHONE, "");
    }

    public void setPhoneNumber(String phoneNumber) {
        preferences.edit().putString(KEY_PHONE, phoneNumber).apply();
    }

    /** Items at or below this quantity are low stock. */
    public int getThreshold() {
        return preferences.getInt(KEY_THRESHOLD, DEFAULT_THRESHOLD);
    }

    public void setThreshold(int threshold) {
        preferences.edit().putInt(KEY_THRESHOLD, threshold).apply();
    }

    public synchronized Set<Integer> getAlertedIds() {
        Set<Integer> ids = new HashSet<>();
        for (String id : preferences.getStringSet(KEY_ALERTED_IDS, new HashSet<>())) {
            try {
                ids.add(Integer.parseInt(id));
            } catch (NumberFormatException ignored) {
                // A corrupted entry only means that item may be alerted once more.
            }
        }
        return ids;
    }

    public synchronized void markAlerted(int itemId) {
        Set<String> ids = new HashSet<>(preferences.getStringSet(KEY_ALERTED_IDS, new HashSet<>()));
        ids.add(String.valueOf(itemId));
        preferences.edit().putStringSet(KEY_ALERTED_IDS, ids).apply();
    }

    public synchronized void clearAlerted(Collection<Integer> itemIds) {
        if (itemIds.isEmpty()) {
            return;
        }
        Set<String> ids = new HashSet<>(preferences.getStringSet(KEY_ALERTED_IDS, new HashSet<>()));
        for (Integer itemId : itemIds) {
            ids.remove(String.valueOf(itemId));
        }
        preferences.edit().putStringSet(KEY_ALERTED_IDS, ids).apply();
    }

    /** Forget all alerts, used when the threshold changes so items are re-evaluated. */
    public synchronized void clearAllAlerted() {
        preferences.edit().remove(KEY_ALERTED_IDS).apply();
    }
}
