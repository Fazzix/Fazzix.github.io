package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.fazz.abdurahiminventoryappprojecttwo.security.AuthResult;
import com.fazz.abdurahiminventoryappprojecttwo.security.AuthService;
import com.fazz.abdurahiminventoryappprojecttwo.security.SessionManager;

import java.util.concurrent.Executor;

/**
 * Runs login and registration off the main thread (password hashing is deliberately slow) and
 * publishes the result to the login or registration screen.
 */
public class AuthViewModel extends ViewModel {

    private static final String TAG = "AuthViewModel";

    private final AuthService authService;
    private final SessionManager sessionManager;
    private final Executor executor;

    private final MutableLiveData<Boolean> busy = new MutableLiveData<>(false);
    private final MutableLiveData<Event<AuthResult>> result = new MutableLiveData<>();

    AuthViewModel(AuthService authService, SessionManager sessionManager, Executor executor) {
        this.authService = authService;
        this.sessionManager = sessionManager;
        this.executor = executor;
    }

    /** True while a request is running; screens disable their buttons to prevent double submits. */
    public LiveData<Boolean> isBusy() {
        return busy;
    }

    public LiveData<Event<AuthResult>> getResult() {
        return result;
    }

    public void login(String username, String password) {
        if (!markBusy()) {
            return;
        }
        executor.execute(() -> {
            AuthResult outcome;
            try {
                outcome = authService.login(username, password);
                if (outcome.getStatus() == AuthResult.Status.SUCCESS) {
                    sessionManager.start(outcome.getUserId(), outcome.getUsername());
                }
            } catch (RuntimeException exception) {
                Log.e(TAG, "Login failed unexpectedly", exception);
                outcome = AuthResult.of(AuthResult.Status.ERROR);
            }
            publish(outcome);
        });
    }

    public void register(String username, String password) {
        if (!markBusy()) {
            return;
        }
        executor.execute(() -> {
            AuthResult outcome;
            try {
                outcome = authService.register(username, password);
            } catch (RuntimeException exception) {
                Log.e(TAG, "Registration failed unexpectedly", exception);
                outcome = AuthResult.of(AuthResult.Status.ERROR);
            }
            publish(outcome);
        });
    }

    private boolean markBusy() {
        if (Boolean.TRUE.equals(busy.getValue())) {
            return false;
        }
        busy.setValue(true);
        return true;
    }

    private void publish(AuthResult outcome) {
        result.postValue(new Event<>(outcome));
        busy.postValue(false);
    }
}
