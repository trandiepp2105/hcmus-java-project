package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.auth.LoginRequest;
import com.hotello.androidclient.dto.auth.LoginResponse;
import com.hotello.androidclient.dto.response.ApiResponse;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;
import com.hotello.androidclient.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText emailEditText;
    private EditText passwordEditText;
    private Button signInButton;
    private TextView signUpLink;
    private TextView forgotPasswordLink;
    private TextView continueAsGuestText;
    private TextView termsText;
    private TextView privacyText;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize TokenManager
        TokenManager.init(this);

        // Get API service
        apiService = ApiClient.getInstance().getApiService();

        initializeViews();
        setupClickListeners();

        // Check if already logged in
        if (TokenManager.getInstance().isLoggedIn() && !TokenManager.getInstance().isTokenExpired()) {
            navigateToHome();
        }
    }

    private void initializeViews() {
        emailEditText = findViewById(R.id.etEmail);
        passwordEditText = findViewById(R.id.etPassword);
        signInButton = findViewById(R.id.btnSignIn);
        signUpLink = findViewById(R.id.tvSignUpLink);
        forgotPasswordLink = findViewById(R.id.tvForgetPassword);
        continueAsGuestText = findViewById(R.id.tvContinueAsGuest);
        termsText = findViewById(R.id.tvTerms);
        privacyText = findViewById(R.id.tvPrivacy);
    }

    private void setupClickListeners() {
        signInButton.setOnClickListener(v -> handleLogin());
        signUpLink.setOnClickListener(v -> navigateToSignup());
        forgotPasswordLink.setOnClickListener(v -> handleForgotPassword());
        continueAsGuestText.setOnClickListener(v -> handleContinueAsGuest());
        termsText.setOnClickListener(v -> handleTermsClick());
        privacyText.setOnClickListener(v -> handlePrivacyClick());
    }

    private void handleLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (!validateInput(email, password)) {
            return;
        }

        showLoading(true);

        // Call real login API
        LoginRequest loginRequest = new LoginRequest(email, password);

        apiService.login(loginRequest).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<LoginResponse>> call,
                    Response<ApiResponse<LoginResponse>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<LoginResponse> apiResponse = response.body();

                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        // Save tokens
                        LoginResponse loginData = apiResponse.getData();
                        TokenManager.getInstance().saveTokens(
                                loginData.getAccessToken(),
                                loginData.getRefreshToken(),
                                loginData.getTokenType(),
                                loginData.getExpiresIn());

                        // Save user info with userId from API response
                        // Name will be fetched from profile API in OrderActivity
                        String userName = email.split("@")[0];
                        TokenManager.getInstance().saveUserInfo(loginData.getUserId(), userName, email, null);

                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                        navigateToHome();
                    } else {
                        // API returned success=false
                        String errorMsg = apiResponse.getMessage() != null ? apiResponse.getMessage()
                                : "Đăng nhập thất bại";
                        Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // HTTP error
                    String errorMsg = "Đăng nhập thất bại. Vui lòng kiểm tra lại thông tin.";
                    if (response.code() == 401) {
                        errorMsg = "Email hoặc mật khẩu không đúng";
                    }
                    Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Login failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<LoginResponse>> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Login error: " + t.getMessage(), t);
                Toast.makeText(LoginActivity.this,
                        "Lỗi kết nối. Vui lòng kiểm tra mạng và thử lại.",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateInput(String email, String password) {
        if (email.isEmpty()) {
            emailEditText.setError("Email không được để trống");
            emailEditText.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Email không hợp lệ");
            emailEditText.requestFocus();
            return false;
        }

        if (password.isEmpty()) {
            passwordEditText.setError("Mật khẩu không được để trống");
            passwordEditText.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            passwordEditText.setError("Mật khẩu phải có ít nhất 6 ký tự");
            passwordEditText.requestFocus();
            return false;
        }

        return true;
    }

    private void navigateToHome() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToSignup() {
        Intent intent = new Intent(this, SignupActivity.class);
        startActivity(intent);
    }

    private void handleForgotPassword() {
        Intent intent = new Intent(this, ForgotPasswordActivity.class);
        startActivity(intent);
    }

    private void handleContinueAsGuest() {
        Toast.makeText(this, "Vui lòng đăng nhập để sử dụng ứng dụng", Toast.LENGTH_SHORT).show();
    }

    private void handleTermsClick() {
        Toast.makeText(this, "Xem Điều khoản và Điều kiện", Toast.LENGTH_SHORT).show();
    }

    private void handlePrivacyClick() {
        Toast.makeText(this, "Xem Chính sách bảo vệ dữ liệu", Toast.LENGTH_SHORT).show();
    }

    private void showLoading(boolean show) {
        signInButton.setEnabled(!show);
        emailEditText.setEnabled(!show);
        passwordEditText.setEnabled(!show);

        if (show) {
            signInButton.setText("Đang đăng nhập...");
        } else {
            signInButton.setText(R.string.sign_in);
        }
    }
}
