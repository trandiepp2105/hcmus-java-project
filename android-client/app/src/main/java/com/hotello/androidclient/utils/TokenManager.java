package com.hotello.androidclient.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * TokenManager handles JWT token storage and retrieval
 * Uses SharedPreferences for secure token persistence
 */
public class TokenManager {

    private static final String PREF_NAME = "hotello_auth";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_TOKEN_TYPE = "token_type";
    private static final String KEY_EXPIRES_IN = "expires_in";
    private static final String KEY_LOGIN_TIME = "login_time";

    // User info keys
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_PHONE = "user_phone";

    private static TokenManager instance;
    private final SharedPreferences preferences;

    private TokenManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Initialize TokenManager (call from Application class)
     */
    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new TokenManager(context);
        }
    }

    /**
     * Get singleton instance
     */
    public static synchronized TokenManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("TokenManager not initialized. Call init(context) first.");
        }
        return instance;
    }

    /**
     * Save tokens after successful login
     */
    public void saveTokens(String accessToken, String refreshToken, String tokenType, Long expiresIn) {
        preferences.edit()
                .putString(KEY_ACCESS_TOKEN, accessToken)
                .putString(KEY_REFRESH_TOKEN, refreshToken)
                .putString(KEY_TOKEN_TYPE, tokenType != null ? tokenType : "Bearer")
                .putLong(KEY_EXPIRES_IN, expiresIn != null ? expiresIn : 0)
                .putLong(KEY_LOGIN_TIME, System.currentTimeMillis())
                .apply();
    }

    /**
     * Get access token
     */
    public String getAccessToken() {
        return preferences.getString(KEY_ACCESS_TOKEN, null);
    }

    /**
     * Get refresh token
     */
    public String getRefreshToken() {
        return preferences.getString(KEY_REFRESH_TOKEN, null);
    }

    /**
     * Get token type (usually "Bearer")
     */
    public String getTokenType() {
        return preferences.getString(KEY_TOKEN_TYPE, "Bearer");
    }

    /**
     * Get Authorization header value
     */
    public String getAuthorizationHeader() {
        String token = getAccessToken();
        if (token != null && !token.isEmpty()) {
            return getTokenType() + " " + token;
        }
        return null;
    }

    /**
     * Check if user is logged in (has valid token)
     */
    public boolean isLoggedIn() {
        String token = getAccessToken();
        return token != null && !token.isEmpty();
    }

    /**
     * Check if token is expired
     */
    public boolean isTokenExpired() {
        long loginTime = preferences.getLong(KEY_LOGIN_TIME, 0);
        long expiresIn = preferences.getLong(KEY_EXPIRES_IN, 0);

        if (loginTime == 0 || expiresIn == 0) {
            return true;
        }

        long currentTime = System.currentTimeMillis();
        long expirationTime = loginTime + (expiresIn * 1000); // expiresIn is in seconds

        return currentTime >= expirationTime;
    }

    /**
     * Clear all tokens (logout)
     */
    public void clearTokens() {
        preferences.edit()
                .remove(KEY_ACCESS_TOKEN)
                .remove(KEY_REFRESH_TOKEN)
                .remove(KEY_TOKEN_TYPE)
                .remove(KEY_EXPIRES_IN)
                .remove(KEY_LOGIN_TIME)
                .remove(KEY_USER_ID)
                .remove(KEY_USER_NAME)
                .remove(KEY_USER_EMAIL)
                .remove(KEY_USER_PHONE)
                .apply();
    }

    /**
     * Save user info after successful login
     */
    public void saveUserInfo(Integer userId, String userName, String userEmail, String userPhone) {
        SharedPreferences.Editor editor = preferences.edit();
        if (userId != null) {
            editor.putInt(KEY_USER_ID, userId);
        }
        if (userName != null) {
            editor.putString(KEY_USER_NAME, userName);
        }
        if (userEmail != null) {
            editor.putString(KEY_USER_EMAIL, userEmail);
        }
        if (userPhone != null) {
            editor.putString(KEY_USER_PHONE, userPhone);
        }
        editor.apply();
    }

    /**
     * Get user ID
     */
    public int getUserId() {
        return preferences.getInt(KEY_USER_ID, -1);
    }

    /**
     * Get user name
     */
    public String getUserName() {
        return preferences.getString(KEY_USER_NAME, null);
    }

    /**
     * Get user email
     */
    public String getUserEmail() {
        return preferences.getString(KEY_USER_EMAIL, null);
    }

    /**
     * Get user phone
     */
    public String getUserPhone() {
        return preferences.getString(KEY_USER_PHONE, null);
    }
}
