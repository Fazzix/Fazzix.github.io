package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.fazz.abdurahiminventoryappprojecttwo.InventoryApp;
import com.fazz.abdurahiminventoryappprojecttwo.R;
import com.fazz.abdurahiminventoryappprojecttwo.security.AuthResult;

/**
 * Account creation screen. Rules are enforced by {@code InputValidator}; this screen only shows
 * the result next to the relevant field.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText usernameEditText;
    private EditText passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.registerMain));

        usernameEditText = findViewById(R.id.editTextRegisterUsername);
        passwordEditText = findViewById(R.id.editTextRegisterPassword);
        Button registerButton = findViewById(R.id.buttonRegisterAccount);
        Button backToLoginButton = findViewById(R.id.buttonBackToLogin);

        AuthViewModel viewModel = new ViewModelProvider(
                this, new AppViewModelFactory(InventoryApp.container(this))).get(AuthViewModel.class);
        viewModel.isBusy().observe(this, busy -> registerButton.setEnabled(!busy));
        viewModel.getResult().observe(this, event -> {
            AuthResult result = event.getContentIfNotHandled();
            if (result != null) {
                handleResult(result);
            }
        });

        registerButton.setOnClickListener(view -> viewModel.register(
                usernameEditText.getText().toString(),
                passwordEditText.getText().toString()));
        backToLoginButton.setOnClickListener(view -> finish());
    }

    private void handleResult(AuthResult result) {
        switch (result.getStatus()) {
            case SUCCESS:
                Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show();
                finish();
                break;
            case INVALID_INPUT:
                usernameEditText.setError(ValidationMessages.forError(
                        this, result.getUsernameError(), ValidationMessages.Field.USERNAME));
                passwordEditText.setError(ValidationMessages.forError(
                        this, result.getPasswordError(), ValidationMessages.Field.PASSWORD));
                break;
            case USERNAME_TAKEN:
                usernameEditText.setError(getString(R.string.error_username_taken));
                break;
            default:
                Toast.makeText(this, R.string.generic_error, Toast.LENGTH_SHORT).show();
                break;
        }
    }
}
