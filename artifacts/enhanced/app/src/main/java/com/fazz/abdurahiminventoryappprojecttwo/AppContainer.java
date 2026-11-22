package com.fazz.abdurahiminventoryappprojecttwo;

import android.content.Context;

import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertPolicy;
import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertPreferences;
import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertService;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryRepository;
import com.fazz.abdurahiminventoryappprojecttwo.data.RoomInventoryRepository;
import com.fazz.abdurahiminventoryappprojecttwo.data.RoomUserRepository;
import com.fazz.abdurahiminventoryappprojecttwo.data.room.InventoryRoomDatabase;
import com.fazz.abdurahiminventoryappprojecttwo.security.AuthService;
import com.fazz.abdurahiminventoryappprojecttwo.security.LoginThrottle;
import com.fazz.abdurahiminventoryappprojecttwo.security.PasswordHasher;
import com.fazz.abdurahiminventoryappprojecttwo.security.SessionManager;
import com.fazz.abdurahiminventoryappprojecttwo.security.SharedPrefsAttemptStore;
import com.fazz.abdurahiminventoryappprojecttwo.validation.InputValidator;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Creates the app's shared objects once and hands them to the screens that need them.
 *
 * <p>Enhancement Three swaps the old {@code SQLiteOpenHelper} repositories for Room while keeping
 * the same interfaces, so ViewModels and activities did not need a rewrite of their contracts.</p>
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
    public final InventoryRoomDatabase database;

    AppContainer(Context context) {
        database = InventoryRoomDatabase.getInstance(context);
        inventoryRepository = new RoomInventoryRepository(database);
        sessionManager = new SessionManager(context, System::currentTimeMillis);
        LoginThrottle throttle = new LoginThrottle(
                new SharedPrefsAttemptStore(context), System::currentTimeMillis);
        authService = new AuthService(
                new RoomUserRepository(database), new PasswordHasher(), throttle, validator);
        alertPreferences = new AlertPreferences(context);
        alertService = new AlertService(context, alertPreferences, new AlertPolicy());
    }
}
