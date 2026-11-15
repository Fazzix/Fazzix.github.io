package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.fazz.abdurahiminventoryappprojecttwo.AppContainer;
import com.fazz.abdurahiminventoryappprojecttwo.InventoryApp;
import com.fazz.abdurahiminventoryappprojecttwo.R;
import com.fazz.abdurahiminventoryappprojecttwo.security.AuthResult;

/**
 * Login screen and app entry point. Skips straight to the inventory if a session is still active.
 */
public class MainActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppContainer container = InventoryApp.container(this);
        if (container.sessionManager.isActive()) {
            openInventoryScreen();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.main));

        usernameEditText = findViewById(R.id.editTextUsername);
        passwordEditText = findViewById(R.id.editTextPassword);
        Button loginButton = findViewById(R.id.buttonLogin);
        Button createAccountButton = findViewById(R.id.buttonCreateAccount);

        AuthViewModel viewModel = new ViewModelProvider(this, new AppViewModelFactory(container))
                .get(AuthViewModel.class);
        viewModel.isBusy().observe(this, busy -> loginButton.setEnabled(!busy));
        viewModel.getResult().observe(this, event -> {
            AuthResult result = event.getContentIfNotHandled();
            if (result != null) {
                handleResult(result);
            }
        });

        loginButton.setOnClickListener(view -> viewModel.login(
                usernameEditText.getText().toString(),
                passwordEditText.getText().toString()));
        createAccountButton.setOnClickListener(view ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void handleResult(AuthResult result) {
        switch (result.getStatus()) {
            case SUCCESS:
                Toast.makeText(this, R.string.login_success, Toast.LENGTH_SHORT).show();
                openInventoryScreen();
                break;
            case INVALID_INPUT:
                usernameEditText.setError(ValidationMessages.forError(
                        this, result.getUsernameError(), ValidationMessages.Field.USERNAME));
                passwordEditText.setError(ValidationMessages.forError(
                        this, result.getPasswordError(), ValidationMessages.Field.PASSWORD));
                break;
            case LOCKED:
                passwordEditText.setText("");
                long minutes = Math.max(1, (result.getLockRemainingMillis() + 59_999) / 60_000);
                Toast.makeText(this, getResources().getQuantityString(
                        R.plurals.login_locked, (int) minutes, (int) minutes), Toast.LENGTH_LONG).show();
                break;
            case INVALID_CREDENTIALS:
                passwordEditText.setText("");
                Toast.makeText(this, R.string.login_invalid_credentials, Toast.LENGTH_SHORT).show();
                break;
            default:
                Toast.makeText(this, R.string.generic_error, Toast.LENGTH_SHORT).show();
                break;
        }
    }

    /** Clears the back stack so pressing Back from the inventory does not return to login. */
    private void openInventoryScreen() {
        Intent intent = new Intent(this, InventoryActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
