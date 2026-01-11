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
import com.hotello.androidclient.dto.auth.RegisterRequest;
import com.hotello.androidclient.dto.otp.OtpRequest;
import com.hotello.androidclient.dto.otp.OtpResponse;
import com.hotello.androidclient.model.user.UserResponse;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupActivity extends AppCompatActivity {

    private static final String TAG = "SignupActivity";

    private EditText nameEditText;
    private EditText emailEditText;
    private EditText phoneEditText;
    private EditText passwordEditText;
    private EditText rePasswordEditText;
    private Button signupButton;
    private TextView loginText;
    private TextView continueAsGuestText;
    private TextView termsText;
    private TextView privacyText;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        apiService = ApiClient.getInstance().getApiService();

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        nameEditText = findViewById(R.id.input_name);
        emailEditText = findViewById(R.id.input_email);
        phoneEditText = findViewById(R.id.input_phone);
        passwordEditText = findViewById(R.id.input_password);
        rePasswordEditText = findViewById(R.id.input_repassword);
        signupButton = findViewById(R.id.btn_signup);
        loginText = findViewById(R.id.tv_login);
        continueAsGuestText = findViewById(R.id.tv_continue_guest);
        termsText = findViewById(R.id.tv_terms);
        privacyText = findViewById(R.id.tv_privacy);
    }

    private void setupClickListeners() {
        signupButton.setOnClickListener(v -> handleSignup());
        loginText.setOnClickListener(v -> navigateToLogin());
        continueAsGuestText.setOnClickListener(v -> handleContinueAsGuest());
        termsText.setOnClickListener(v -> handleTermsClick());
        privacyText.setOnClickListener(v -> handlePrivacyClick());
    }

    private void handleSignup() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String rePassword = rePasswordEditText.getText().toString().trim();

        if (!validateInput(name, email, phone, password, rePassword)) {
            return;
        }

        showLoading(true);

        // Call register API
        RegisterRequest request = new RegisterRequest(name, email, password, phone);

        apiService.register(request).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(Call<UserResponse> call, Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse user = response.body();
                    // Send OTP after successful registration
                    sendOtpAndNavigate(user.getId().intValue(), email);
                } else {
                    showLoading(false);
                    String errorMsg = "Đăng ký thất bại";
                    if (response.code() == 409) {
                        errorMsg = "Email hoặc số điện thoại đã tồn tại";
                    } else if (response.code() == 400) {
                        errorMsg = "Thông tin không hợp lệ. Vui lòng kiểm tra lại.";
                    }
                    Toast.makeText(SignupActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Register failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<UserResponse> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Register error: " + t.getMessage(), t);
                Toast.makeText(SignupActivity.this,
                        "Lỗi kết nối. Vui lòng kiểm tra mạng và thử lại.",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendOtpAndNavigate(Integer userId, String email) {
        OtpRequest otpRequest = new OtpRequest(email);
        apiService.generateOtp(otpRequest).enqueue(new Callback<OtpResponse>() {
            @Override
            public void onResponse(Call<OtpResponse> call, Response<OtpResponse> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(SignupActivity.this,
                            "Mã OTP đã được gửi đến email của bạn", Toast.LENGTH_SHORT).show();
                    // Navigate to OTP verification screen
                    Intent intent = new Intent(SignupActivity.this, OtpVerifyActivity.class);
                    intent.putExtra("EMAIL", email);
                    intent.putExtra("USER_ID", userId);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(SignupActivity.this,
                            "Không thể gửi OTP. Vui lòng thử đăng nhập.", Toast.LENGTH_SHORT).show();
                    navigateToLogin();
                }
            }

            @Override
            public void onFailure(Call<OtpResponse> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Send OTP error: " + t.getMessage(), t);
                Toast.makeText(SignupActivity.this,
                        "Lỗi gửi OTP. Vui lòng thử đăng nhập.", Toast.LENGTH_SHORT).show();
                navigateToLogin();
            }
        });
    }

    private boolean validateInput(String name, String email, String phone, String password, String rePassword) {
        if (name.isEmpty()) {
            nameEditText.setError("Họ và tên không được để trống");
            nameEditText.requestFocus();
            return false;
        }

        if (name.length() < 2) {
            nameEditText.setError("Họ và tên phải có ít nhất 2 ký tự");
            nameEditText.requestFocus();
            return false;
        }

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

        if (phone.isEmpty()) {
            phoneEditText.setError("Số điện thoại không được để trống");
            phoneEditText.requestFocus();
            return false;
        }

        if (!phone.matches("^[0-9]{10}$")) {
            phoneEditText.setError("Số điện thoại phải có 10 chữ số");
            phoneEditText.requestFocus();
            return false;
        }

        if (password.isEmpty()) {
            passwordEditText.setError("Mật khẩu không được để trống");
            passwordEditText.requestFocus();
            return false;
        }

        if (password.length() < 8) {
            passwordEditText.setError("Mật khẩu phải có ít nhất 8 ký tự");
            passwordEditText.requestFocus();
            return false;
        }

        // Check password complexity
        if (!password.matches(".*[A-Z].*")) {
            passwordEditText.setError("Mật khẩu phải có ít nhất 1 chữ hoa");
            passwordEditText.requestFocus();
            return false;
        }

        if (!password.matches(".*[0-9].*")) {
            passwordEditText.setError("Mật khẩu phải có ít nhất 1 số");
            passwordEditText.requestFocus();
            return false;
        }

        if (!password.matches(".*[@$!%*?&].*")) {
            passwordEditText.setError("Mật khẩu phải có ít nhất 1 ký tự đặc biệt (@$!%*?&)");
            passwordEditText.requestFocus();
            return false;
        }

        if (!password.equals(rePassword)) {
            rePasswordEditText.setError("Mật khẩu xác nhận không khớp");
            rePasswordEditText.requestFocus();
            return false;
        }

        return true;
    }

    private void showLoading(boolean show) {
        signupButton.setEnabled(!show);
        nameEditText.setEnabled(!show);
        emailEditText.setEnabled(!show);
        phoneEditText.setEnabled(!show);
        passwordEditText.setEnabled(!show);
        rePasswordEditText.setEnabled(!show);

        if (show) {
            signupButton.setText("Đang đăng ký...");
        } else {
            signupButton.setText("Đăng ký");
        }
    }

    private void navigateToLogin() {
        finish();
    }

    private void handleContinueAsGuest() {
        Toast.makeText(this, "Tiếp tục với vai trò khách", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void handleTermsClick() {
        Toast.makeText(this, "Xem Điều khoản và Điều kiện", Toast.LENGTH_SHORT).show();
    }

    private void handlePrivacyClick() {
        Toast.makeText(this, "Xem Chính sách bảo vệ dữ liệu", Toast.LENGTH_SHORT).show();
    }
}
