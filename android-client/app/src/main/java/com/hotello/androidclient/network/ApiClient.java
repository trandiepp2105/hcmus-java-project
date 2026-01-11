package com.hotello.androidclient.network;

import android.util.Log;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

/**
 * Singleton class for managing Retrofit API client
 * 
 * This class provides a centralized configuration for all API calls in the
 * application.
 * It implements the Singleton pattern to ensure only one Retrofit instance
 * exists.
 * 
 * Features:
 * - HTTP request/response logging for debugging
 * - Configurable timeouts
 * - Gson JSON converter
 * - Single ApiService instance
 * 
 * Usage:
 * 
 * <pre>
 * ApiService apiService = ApiClient.getInstance().getApiService();
 * Call<UserResponse> call = apiService.getUserById(1L);
 * </pre>
 * 
 * @author Hotello Android Team
 * @version 1.0
 */
public class ApiClient {

    private static final String TAG = "ApiClient";

    /**
     * Base URL for the backend API
     * 
     * Development: http://10.0.2.2:8080/ (Android emulator localhost)
     * Production: https://api.hotello.com/
     * 
     * Note: 10.0.2.2 is the special IP for Android emulator to access host
     * machine's localhost
     * For physical device testing, use your computer's IP address (e.g.,
     * http://192.168.1.100:8080/)
     */
    private static final String BASE_URL = "http://10.0.2.2:8080/";

    // Singleton instance
    private static ApiClient instance;

    // Retrofit instance
    private final Retrofit retrofit;

    // API Service
    private final ApiService apiService;

    /**
     * Private constructor to enforce Singleton pattern
     * Initializes Retrofit with logging, timeouts, and Gson converter
     */
    private ApiClient() {
        // Create logging interceptor for debugging
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(
                message -> System.out.println("HTTP: " + message));
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Build OkHttpClient with interceptors and timeouts
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor()) // Add auth interceptor for JWT
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        // Build Retrofit instance
        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        // Create API service implementation
        apiService = retrofit.create(ApiService.class);

        System.out.println("ApiClient initialized with base URL: " + BASE_URL);
    }

    /**
     * Get the singleton instance of ApiClient
     * Thread-safe lazy initialization
     * 
     * @return the singleton ApiClient instance
     */
    public static synchronized ApiClient getInstance() {
        if (instance == null) {
            instance = new ApiClient();
        }
        return instance;
    }

    /**
     * Get the ApiService instance for making API calls
     * 
     * @return ApiService instance
     */
    public ApiService getApiService() {
        return apiService;
    }

    /**
     * Get the Retrofit instance (for advanced use cases)
     * 
     * @return Retrofit instance
     */
    public Retrofit getRetrofit() {
        return retrofit;
    }

    /**
     * Get the current base URL
     * 
     * @return base URL string
     */
    public String getBaseUrl() {
        return BASE_URL;
    }
}
