package com.fazz.abdurahiminventoryappprojecttwo;

import android.content.Context;

import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertPolicy;
import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertPreferences;
import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertService;
import com.fazz.abdurahiminventoryappprojecttwo.data.DatabaseHelper;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryRepository;
import com.fazz.abdurahiminventoryappprojecttwo.data.SqliteInventoryRepository;
import com.fazz.abdurahiminventoryappprojecttwo.data.SqliteUserRepository;
import com.fazz.abdurahiminventoryappprojecttwo.security.AuthService;
import com.fazz.abdurahiminventoryappprojecttwo.security.LoginThrottle;
import com.fazz.abdurahiminventoryappprojecttwo.security.PasswordHasher;
import com.fazz.abdurahiminventoryappprojecttwo.security.SessionManager;
import com.fazz.abdurahiminventoryappprojecttwo.security.SharedPrefsAttemptStore;
import com.fazz.abdurahiminventoryappprojecttwo.validation.InputValidator;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Creates the app's shared objects once and hands them to the screens that need them. Screens
 * receive interfaces and services from here instead of constructing a database helper each time.
 */
public final class AppContainer {

    /** A single thread keeps database writes in order and off the main thread. */
    public final ExecutorService backgroundExecutor = Executors.newSingleThreadExecutor();
    public final InputValidator validator = new InputValidator();
    public final InventoryRepository inventoryRepository;
    public final SessionManager sessionManager;
    public final AuthService authService;
    public final AlertPreferences alertPreferences;
    public final AlertService alertService;

    AppContainer(Context context) {
        DatabaseHelper databaseHelper = new DatabaseHelper(context);
        inventoryRepository = new SqliteInventoryRepository(databaseHelper);
        sessionManager = new SessionManager(context, System::currentTimeMillis);
        LoginThrottle throttle = new LoginThrottle(
                new SharedPrefsAttemptStore(context), System::currentTimeMillis);
        authService = new AuthService(
                new SqliteUserRepository(databaseHelper), new PasswordHasher(), throttle, validator);
        alertPreferences = new AlertPreferences(context);
        alertService = new AlertService(context, alertPreferences, new AlertPolicy());
    }
}
