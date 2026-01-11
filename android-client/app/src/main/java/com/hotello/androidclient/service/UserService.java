package com.hotello.androidclient.service;

import android.util.Log;

import androidx.annotation.NonNull;

import com.hotello.androidclient.model.user.CreateUserRequest;
import com.hotello.androidclient.model.user.UserResponse;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Service class for User-related API operations
 * 
 * This service wraps the Retrofit API calls and provides simplified callbacks
 * for Activities and Fragments to consume. It handles error logging and
 * response processing.
 * 
 * Usage Example:
 * <pre>
 * UserService userService = new UserService();
 * userService.createUser("john_doe", "john@example.com", "password123", 
 *     new UserService.UserCallback() {
 *         public void onSuccess(UserResponse user) {
 *             // Handle success
 *         }
 *         public void onError(String errorMessage) {
 *             // Handle error
 *         }
 *     }
 * );
 * </pre>
 * 
 * @author Hotello Android Team
 * @version 1.0
 */
public class UserService {
    
    private static final String TAG = "UserService";
    private final ApiService apiService;
    
    /**
     * Constructor initializes the API service
     */
    public UserService() {
        this.apiService = ApiClient.getInstance().getApiService();
    }
    
    /**
     * Callback interface for single user operations
     */
    public interface UserCallback {
        void onSuccess(UserResponse user);
        void onError(String errorMessage);
    }
    
    /**
     * Callback interface for user list operations
     */
    public interface UserListCallback {
        void onSuccess(List<UserResponse> users);
        void onError(String errorMessage);
    }
    
    /**
     * Create a new user account
     * 
     * @param username the username (3-50 characters)
     * @param email the email address (valid format)
     * @param password the password (minimum 6 characters)
     * @param callback callback for handling success/error
     */
    public void createUser(String username, String email, String password, UserCallback callback) {
        Log.d(TAG, "Creating user: " + username);
        
        CreateUserRequest request = new CreateUserRequest(username, email, password);
        Call<UserResponse> call = apiService.createUser(request);
        
        call.enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(@NonNull Call<UserResponse> call, @NonNull Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.i(TAG, "User created successfully: " + response.body().getName());
                    callback.onSuccess(response.body());
                } else {
                    String errorMsg = "Failed to create user. Code: " + response.code();
                    Log.e(TAG, errorMsg);
                    callback.onError(errorMsg);
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                String errorMsg = "Network error: " + t.getMessage();
                Log.e(TAG, errorMsg, t);
                callback.onError(errorMsg);
            }
        });
    }
    
    /**
     * Get all users in the system
     * 
     * @param callback callback for handling success/error
     */
    public void getAllUsers(UserListCallback callback) {
        Log.d(TAG, "Fetching all users");
        
        Call<List<UserResponse>> call = apiService.getAllUsers();
        
        call.enqueue(new Callback<List<UserResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<UserResponse>> call, @NonNull Response<List<UserResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.i(TAG, "Retrieved " + response.body().size() + " users");
                    callback.onSuccess(response.body());
                } else {
                    String errorMsg = "Failed to fetch users. Code: " + response.code();
                    Log.e(TAG, errorMsg);
                    callback.onError(errorMsg);
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<List<UserResponse>> call, @NonNull Throwable t) {
                String errorMsg = "Network error: " + t.getMessage();
                Log.e(TAG, errorMsg, t);
                callback.onError(errorMsg);
            }
        });
    }
    
    /**
     * Get a user by their ID
     * 
     * @param userId the unique user ID
     * @param callback callback for handling success/error
     */
    public void getUserById(Long userId, UserCallback callback) {
        Log.d(TAG, "Fetching user by ID: " + userId);
        
        Call<UserResponse> call = apiService.getUserById(userId);
        
        call.enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(@NonNull Call<UserResponse> call, @NonNull Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.i(TAG, "User found: " + response.body().getName());
                    callback.onSuccess(response.body());
                } else if (response.code() == 404) {
                    String errorMsg = "User not found with ID: " + userId;
                    Log.e(TAG, errorMsg);
                    callback.onError(errorMsg);
                } else {
                    String errorMsg = "Failed to fetch user. Code: " + response.code();
                    Log.e(TAG, errorMsg);
                    callback.onError(errorMsg);
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                String errorMsg = "Network error: " + t.getMessage();
                Log.e(TAG, errorMsg, t);
                callback.onError(errorMsg);
            }
        });
    }
    
    /**
     * Get a user by their username
     * 
     * @param username the username to search for
     * @param callback callback for handling success/error
     */
    public void getUserByUsername(String username, UserCallback callback) {
        Log.d(TAG, "Fetching user by username: " + username);
        
        Call<UserResponse> call = apiService.getUserByUsername(username);
        
        call.enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(@NonNull Call<UserResponse> call, @NonNull Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.i(TAG, "User found: " + response.body().getName());
                    callback.onSuccess(response.body());
                } else if (response.code() == 404) {
                    String errorMsg = "User not found with username: " + username;
                    Log.e(TAG, errorMsg);
                    callback.onError(errorMsg);
                } else {
                    String errorMsg = "Failed to fetch user. Code: " + response.code();
                    Log.e(TAG, errorMsg);
                    callback.onError(errorMsg);
                }
            }
            
            @Override
            public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                String errorMsg = "Network error: " + t.getMessage();
                Log.e(TAG, errorMsg, t);
                callback.onError(errorMsg);
            }
        });
    }
}
