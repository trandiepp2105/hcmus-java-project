package com.hotello.androidclient.network;

import com.hotello.androidclient.utils.TokenManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * OkHttp Interceptor to add JWT Authorization header to requests
 */
public class AuthInterceptor implements Interceptor {

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();

        // Skip auth header for login endpoint
        if (originalRequest.url().encodedPath().contains("/api/auth/login")) {
            return chain.proceed(originalRequest);
        }

        // Get authorization header from TokenManager
        String authHeader = null;
        try {
            authHeader = TokenManager.getInstance().getAuthorizationHeader();
        } catch (IllegalStateException e) {
            // TokenManager not initialized, skip auth header
            return chain.proceed(originalRequest);
        }

        // If no token, proceed without auth header
        if (authHeader == null || authHeader.isEmpty()) {
            return chain.proceed(originalRequest);
        }

        // Add Authorization header
        Request authenticatedRequest = originalRequest.newBuilder()
                .header("Authorization", authHeader)
                .build();

        return chain.proceed(authenticatedRequest);
    }
}
