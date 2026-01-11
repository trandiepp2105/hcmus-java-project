package com.hotello.androidclient.ui.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.R;
import com.hotello.androidclient.model.user.UserResponse;
import com.hotello.androidclient.service.UserService;

import java.util.List;

/**
 * Demo Activity for testing User API endpoints
 * 
 * This activity provides a simple UI to test all User API operations:
 * - Create user
 * - Get all users
 * - Get user by ID
 * - Get user by username
 * 
 * @author Hotello Android Team
 * @version 1.0
 */
public class UserTestActivity extends AppCompatActivity {
    
    private UserService userService;
    
    private EditText etUsername, etEmail, etPassword, etUserId, etSearchUsername;
    private TextView tvResult;
    private ScrollView scrollView;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_test);
        
        // Initialize UserService
        userService = new UserService();
        
        // Initialize views
        initViews();
        
        // Setup button listeners
        setupListeners();
    }
    
    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etUserId = findViewById(R.id.et_user_id);
        etSearchUsername = findViewById(R.id.et_search_username);
        
        tvResult = findViewById(R.id.tv_result);
        scrollView = findViewById(R.id.scroll_view);
    }
    
    private void setupListeners() {
        Button btnCreateUser = findViewById(R.id.btn_create_user);
        Button btnGetAllUsers = findViewById(R.id.btn_get_all_users);
        Button btnGetUserById = findViewById(R.id.btn_get_user_by_id);
        Button btnGetUserByUsername = findViewById(R.id.btn_get_user_by_username);
        Button btnClearResult = findViewById(R.id.btn_clear_result);
        
        btnCreateUser.setOnClickListener(v -> testCreateUser());
        btnGetAllUsers.setOnClickListener(v -> testGetAllUsers());
        btnGetUserById.setOnClickListener(v -> testGetUserById());
        btnGetUserByUsername.setOnClickListener(v -> testGetUserByUsername());
        btnClearResult.setOnClickListener(v -> clearResult());
    }
    
    /**
     * Test creating a new user
     */
    private void testCreateUser() {
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showToast("Please fill all fields");
            return;
        }
        
        appendResult("Creating user: " + username + "...\n");
        
        userService.createUser(username, email, password, new UserService.UserCallback() {
            @Override
            public void onSuccess(UserResponse user) {
                runOnUiThread(() -> {
                    appendResult("✓ User created successfully!\n");
                    appendResult(formatUserResponse(user));
                    showToast("User created: " + user.getName());
                    clearInputFields();
                });
            }
            
            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> {
                    appendResult("✗ Error: " + errorMessage + "\n\n");
                    showToast("Failed to create user");
                });
            }
        });
    }
    
    /**
     * Test getting all users
     */
    private void testGetAllUsers() {
        appendResult("Fetching all users...\n");
        
        userService.getAllUsers(new UserService.UserListCallback() {
            @Override
            public void onSuccess(List<UserResponse> users) {
                runOnUiThread(() -> {
                    appendResult("✓ Retrieved " + users.size() + " users:\n\n");
                    for (UserResponse user : users) {
                        appendResult(formatUserResponse(user));
                    }
                    showToast("Found " + users.size() + " users");
                });
            }
            
            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> {
                    appendResult("✗ Error: " + errorMessage + "\n\n");
                    showToast("Failed to fetch users");
                });
            }
        });
    }
    
    /**
     * Test getting user by ID
     */
    private void testGetUserById() {
        String userIdStr = etUserId.getText().toString().trim();
        
        if (userIdStr.isEmpty()) {
            showToast("Please enter user ID");
            return;
        }
        
        try {
            Long userId = Long.parseLong(userIdStr);
            appendResult("Fetching user with ID: " + userId + "...\n");
            
            userService.getUserById(userId, new UserService.UserCallback() {
                @Override
                public void onSuccess(UserResponse user) {
                    runOnUiThread(() -> {
                        appendResult("✓ User found:\n");
                        appendResult(formatUserResponse(user));
                        showToast("User found: " + user.getName());
                    });
                }
                
                @Override
                public void onError(String errorMessage) {
                    runOnUiThread(() -> {
                        appendResult("✗ Error: " + errorMessage + "\n\n");
                        showToast("User not found");
                    });
                }
            });
        } catch (NumberFormatException e) {
            showToast("Invalid user ID format");
        }
    }
    
    /**
     * Test getting user by username
     */
    private void testGetUserByUsername() {
        String username = etSearchUsername.getText().toString().trim();
        
        if (username.isEmpty()) {
            showToast("Please enter username");
            return;
        }
        
        appendResult("Fetching user with username: " + username + "...\n");
        
        userService.getUserByUsername(username, new UserService.UserCallback() {
            @Override
            public void onSuccess(UserResponse user) {
                runOnUiThread(() -> {
                    appendResult("✓ User found:\n");
                    appendResult(formatUserResponse(user));
                    showToast("User found: " + user.getName());
                });
            }
            
            @Override
            public void onError(String errorMessage) {
                runOnUiThread(() -> {
                    appendResult("✗ Error: " + errorMessage + "\n\n");
                    showToast("User not found");
                });
            }
        });
    }
    
    /**
     * Format UserResponse for display
     */
    private String formatUserResponse(UserResponse user) {
        return "  ID: " + user.getId() + "\n" +
               "  Username: " + user.getName() + "\n" +
               "  Email: " + user.getEmail() + "\n" +
               "  Created: " + user.getCreatedAt() + "\n" +
               "  Updated: " + user.getCreatedAt() + "\n\n";
    }
    
    /**
     * Append text to result TextView
     */
    private void appendResult(String text) {
        tvResult.append(text);
        scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
    }
    
    /**
     * Clear result TextView
     */
    private void clearResult() {
        tvResult.setText("");
    }
    
    /**
     * Clear input fields after successful creation
     */
    private void clearInputFields() {
        etUsername.setText("");
        etEmail.setText("");
        etPassword.setText("");
    }
    
    /**
     * Show toast message
     */
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
