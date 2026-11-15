package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.Manifest;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.fazz.abdurahiminventoryappprojecttwo.R;
import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertPreferences;
import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertService;
import com.fazz.abdurahiminventoryappprojecttwo.validation.ValidationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Alert settings: the SMS phone number, the low-stock threshold, permission requests, and logout.
 */
public class SettingsActivity extends AuthenticatedActivity {

    private TextView permissionStatusTextView;
    private TextView alertSummaryTextView;
    private EditText phoneEditText;
    private EditText thresholdEditText;
    private AlertPreferences alertPreferences;
    private AlertService alertService;

    private final ActivityResultLauncher<String[]> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), this::onPermissionsResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.settingsMain));

        alertPreferences = container.alertPreferences;
        alertService = container.alertService;

        permissionStatusTextView = findViewById(R.id.textPermissionStatus);
        alertSummaryTextView = findViewById(R.id.textAlertSummary);
        phoneEditText = findViewById(R.id.editTextPhoneNumber);
        thresholdEditText = findViewById(R.id.editTextThreshold);
        Button requestPermissionButton = findViewById(R.id.buttonRequestPermissions);
        Button saveButton = findViewById(R.id.buttonSaveSettings);
        Button backButton = findViewById(R.id.buttonBackToInventory);
        Button logoutButton = findViewById(R.id.buttonLogout);

        if (savedInstanceState == null) {
            phoneEditText.setText(alertPreferences.getPhoneNumber());
            thresholdEditText.setText(String.valueOf(alertPreferences.getThreshold()));
        }

        requestPermissionButton.setOnClickListener(view -> requestPermissions());
        saveButton.setOnClickListener(view -> saveSettings());
        backButton.setOnClickListener(view -> finish());
        logoutButton.setOnClickListener(view -> logOut());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void saveSettings() {
        ValidationResult<String> phone = container.validator
                .validatePhoneNumber(phoneEditText.getText().toString());
        ValidationResult<Integer> threshold = container.validator
                .validateThreshold(thresholdEditText.getText().toString());
        phoneEditText.setError(ValidationMessages.forError(
                this, phone.getError(), ValidationMessages.Field.PHONE));
        thresholdEditText.setError(ValidationMessages.forError(
                this, threshold.getError(), ValidationMessages.Field.THRESHOLD));
        if (!phone.isValid() || !threshold.isValid()) {
            return;
        }

        alertPreferences.setPhoneNumber(phone.getValue());
        if (threshold.getValue() != alertPreferences.getThreshold()) {
            alertPreferences.setThreshold(threshold.getValue());
            // Re-evaluate every item against the new threshold on the next inventory refresh.
            alertPreferences.clearAllAlerted();
        }
        phoneEditText.setText(phone.getValue());
        Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
        updateStatus();
    }

    private void requestPermissions() {
        List<String> needed = new ArrayList<>();
        if (!alertService.hasSmsPermission()) {
            needed.add(Manifest.permission.SEND_SMS);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !alertService.canPostNotifications()) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (needed.isEmpty()) {
            Toast.makeText(this, R.string.permissions_already_granted, Toast.LENGTH_SHORT).show();
            return;
        }
        permissionLauncher.launch(needed.toArray(new String[0]));
    }

    private void onPermissionsResult(Map<String, Boolean> results) {
        if (results.containsValue(false)) {
            Toast.makeText(this, R.string.permissions_partially_denied, Toast.LENGTH_LONG).show();
        }
        updateStatus();
    }

    private void updateStatus() {
        boolean sms = alertService.hasSmsPermission();
        boolean notify = alertService.canPostNotifications();
        boolean hasPhone = !alertPreferences.getPhoneNumber().isEmpty();

        if (sms && notify) {
            permissionStatusTextView.setText(R.string.permissions_all_granted);
        } else if (sms) {
            permissionStatusTextView.setText(R.string.permissions_sms_only);
        } else if (notify) {
            permissionStatusTextView.setText(R.string.permissions_notifications_only);
        } else {
            permissionStatusTextView.setText(R.string.permissions_none);
        }

        int threshold = alertPreferences.getThreshold();
        if (sms && hasPhone) {
            alertSummaryTextView.setText(getString(
                    R.string.alert_summary_sms, threshold, alertPreferences.getPhoneNumber()));
        } else if (sms) {
            alertSummaryTextView.setText(getString(R.string.alert_summary_needs_phone, threshold));
        } else {
            alertSummaryTextView.setText(getString(R.string.alert_summary_no_sms, threshold));
        }
    }
}
