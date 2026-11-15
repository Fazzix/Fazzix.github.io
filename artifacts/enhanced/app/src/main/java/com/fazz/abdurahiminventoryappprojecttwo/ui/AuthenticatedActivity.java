package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.fazz.abdurahiminventoryappprojecttwo.AppContainer;
import com.fazz.abdurahiminventoryappprojecttwo.InventoryApp;
import com.fazz.abdurahiminventoryappprojecttwo.R;

/**
 * Base class for screens that require a signed-in user. Each time the screen is shown it checks
 * the session and returns to the login screen if the user logged out or the session timed out.
 */
public abstract class AuthenticatedActivity extends AppCompatActivity {

    protected AppContainer container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        container = InventoryApp.container(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!container.sessionManager.isActive()) {
            returnToLogin(R.string.session_expired);
            return;
        }
        container.sessionManager.touch();
    }

    protected void logOut() {
        container.sessionManager.end();
        returnToLogin(R.string.logged_out);
    }

    private void returnToLogin(@StringRes int messageRes) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
