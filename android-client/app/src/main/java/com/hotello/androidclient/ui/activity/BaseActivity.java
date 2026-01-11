package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.utils.TokenManager;

/**
 * Base activity that enforces authentication.
 * All activities requiring login should extend this class.
 */
public abstract class BaseActivity extends AppCompatActivity {

    private static final String TAG = "BaseActivity";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Initialize TokenManager if not already done
        TokenManager.init(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkAuthentication();
    }

    /**
     * Checks if user is authenticated. If not, redirects to LoginActivity.
     */
    private void checkAuthentication() {
        TokenManager tokenManager = TokenManager.getInstance();

        if (!tokenManager.isLoggedIn()) {
            Log.d(TAG, "User not logged in, redirecting to LoginActivity");
            redirectToLogin();
            return;
        }

        // Optional: Check if token is expired
        if (tokenManager.isTokenExpired()) {
            Log.d(TAG, "Token expired, redirecting to LoginActivity");
            // Clear expired tokens
            tokenManager.clearTokens();
            redirectToLogin();
        }
    }

    /**
     * Redirects to LoginActivity and clears the back stack.
     */
    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
