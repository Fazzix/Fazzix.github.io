package com.fazz.abdurahiminventoryappprojecttwo.alerts;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.fazz.abdurahiminventoryappprojecttwo.R;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;
import com.fazz.abdurahiminventoryappprojecttwo.ui.InventoryActivity;

import java.util.Collections;
import java.util.List;

/**
 * Sends low-stock alerts as system notifications and, when the user has configured a phone
 * number and granted permission, as SMS messages. One instance lives for the whole app process.
 */
public final class AlertService {

    private static final String TAG = "AlertService";
    private static final String CHANNEL_ID = "low_inventory_alerts";
    private static final String ACTION_SMS_SENT =
            "com.fazz.abdurahiminventoryappprojecttwo.action.LOW_STOCK_SMS_SENT";
    private static final String EXTRA_ITEM_ID = "itemId";

    private final Context context;
    private final AlertPreferences preferences;
    private final AlertPolicy policy;

    public AlertService(Context context, AlertPreferences preferences, AlertPolicy policy) {
        this.context = context.getApplicationContext();
        this.preferences = preferences;
        this.policy = policy;
        createNotificationChannel();
        registerSmsResultReceiver();
    }

    /**
     * Alerts for items that newly fell to or below the threshold and returns them so the screen
     * can show a message. Safe to call from a background thread.
     */
    public synchronized List<InventoryItem> process(List<InventoryItem> items) {
        AlertPolicy.Decision decision = policy.evaluate(
                items, preferences.getThreshold(), preferences.getAlertedIds());
        preferences.clearAlerted(decision.getResolvedIds());
        if (decision.getNewAlerts().isEmpty()) {
            return Collections.emptyList();
        }

        boolean notify = canPostNotifications();
        boolean sms = canSendSms();
        for (InventoryItem item : decision.getNewAlerts()) {
            preferences.markAlerted(item.getId());
            String message = buildMessage(item);
            if (notify) {
                postNotification(item, message);
            }
            if (sms) {
                sendSms(item, message);
            }
        }
        return decision.getNewAlerts();
    }

    public boolean hasSmsPermission() {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    public boolean canPostNotifications() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** SMS needs both the permission and a destination number from Settings. */
    public boolean canSendSms() {
        return hasSmsPermission() && !preferences.getPhoneNumber().isEmpty();
    }

    private String buildMessage(InventoryItem item) {
        if (item.getQuantity() == 0) {
            return context.getString(R.string.alert_message_out_of_stock, item.getItemName());
        }
        return context.getString(R.string.alert_message_low_stock, item.getItemName(), item.getQuantity());
    }

    private void createNotificationChannel() {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.low_stock_channel_name),
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription(context.getString(R.string.low_stock_channel_description));
        manager.createNotificationChannel(channel);
    }

    private void postNotification(InventoryItem item, String message) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            Log.w(TAG, "NotificationManager unavailable; skipped notification for item " + item.getId());
            return;
        }

        Intent openIntent = new Intent(context, InventoryActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                item.getId(),
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_low_stock)
                .setContentTitle(context.getString(R.string.low_stock_notification_title, item.getItemName()))
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        manager.notify(item.getId(), builder.build());
    }

    private void sendSms(InventoryItem item, String message) {
        Intent sentIntent = new Intent(ACTION_SMS_SENT)
                .setPackage(context.getPackageName())
                .putExtra(EXTRA_ITEM_ID, item.getId());
        PendingIntent sentPendingIntent = PendingIntent.getBroadcast(
                context,
                item.getId(),
                sentIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        try {
            getSmsManager().sendTextMessage(
                    preferences.getPhoneNumber(), null, message, sentPendingIntent, null);
        } catch (SecurityException | IllegalArgumentException exception) {
            Log.w(TAG, "Low-stock SMS could not be queued for item " + item.getId(), exception);
            preferences.clearAlerted(Collections.singleton(item.getId()));
        }
    }

    /** getSystemService returns null below API 31, where getDefault is the only option. */
    @SuppressWarnings("deprecation")
    private SmsManager getSmsManager() {
        SmsManager manager = context.getSystemService(SmsManager.class);
        return manager != null ? manager : SmsManager.getDefault();
    }

    /**
     * Listens for the carrier's send result. A failed send clears the item's alerted flag so the
     * alert is retried on the next inventory refresh instead of being silently lost.
     */
    private void registerSmsResultReceiver() {
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context receiverContext, Intent intent) {
                int itemId = intent.getIntExtra(EXTRA_ITEM_ID, -1);
                if (getResultCode() == Activity.RESULT_OK || itemId == -1) {
                    return;
                }
                Log.w(TAG, "Low-stock SMS failed for item " + itemId + ", result code " + getResultCode());
                preferences.clearAlerted(Collections.singleton(itemId));
            }
        };
        IntentFilter filter = new IntentFilter(ACTION_SMS_SENT);
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }
}
