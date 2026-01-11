package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.otp.OtpRequest;
import com.hotello.androidclient.dto.otp.OtpResponse;
import com.hotello.androidclient.dto.otp.OtpVerifyRequest;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpVerifyActivity extends AppCompatActivity {

    private static final String TAG = "OtpVerifyActivity";
    private static final long OTP_TIMEOUT_MS = 180000; // 3 minutes

    private EditText[] otpDigits;
    private Button btnVerify;
    private TextView tvEmail;
    private TextView tvTimer;
    private TextView tvResend;
    private ImageView btnBack;

    private String email;
    private Integer userId;
    private CountDownTimer countDownTimer;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verify);

        apiService = ApiClient.getInstance().getApiService();

        // Get data from intent
        Intent intent = getIntent();
        email = intent.getStringExtra("EMAIL");
        userId = intent.getIntExtra("USER_ID", -1);

        initializeViews();
        setupOtpInputs();
        setupClickListeners();
        startTimer();
    }

    private void initializeViews() {
        otpDigits = new EditText[6];
        otpDigits[0] = findViewById(R.id.otp_digit_1);
        otpDigits[1] = findViewById(R.id.otp_digit_2);
        otpDigits[2] = findViewById(R.id.otp_digit_3);
        otpDigits[3] = findViewById(R.id.otp_digit_4);
        otpDigits[4] = findViewById(R.id.otp_digit_5);
        otpDigits[5] = findViewById(R.id.otp_digit_6);

        btnVerify = findViewById(R.id.btn_verify);
        tvEmail = findViewById(R.id.tv_email);
        tvTimer = findViewById(R.id.tv_timer);
        tvResend = findViewById(R.id.tv_resend);
        btnBack = findViewById(R.id.btn_back);

        tvEmail.setText(email);

        // Focus first digit
        otpDigits[0].requestFocus();
    }

    private void setupOtpInputs() {
        for (int i = 0; i < 6; i++) {
            final int index = i;

            // Auto move to next field when digit is entered
            otpDigits[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (s.length() == 1 && index < 5) {
                        otpDigits[index + 1].requestFocus();
                    }
                    // Auto verify when all 6 digits are entered
                    if (index == 5 && s.length() == 1) {
                        String otp = getOtpCode();
                        if (otp.length() == 6) {
                            handleVerify();
                        }
                    }
                }
            });

            // Handle backspace to move to previous field
            otpDigits[i].setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                    if (otpDigits[index].getText().toString().isEmpty() && index > 0) {
                        otpDigits[index - 1].requestFocus();
                        otpDigits[index - 1].setText("");
                        return true;
                    }
                }
                return false;
            });
        }
    }

    private String getOtpCode() {
        StringBuilder otp = new StringBuilder();
        for (EditText digit : otpDigits) {
            otp.append(digit.getText().toString());
        }
        return otp.toString();
    }

    private void clearOtpInputs() {
        for (EditText digit : otpDigits) {
            digit.setText("");
        }
        otpDigits[0].requestFocus();
    }

    private void setupClickListeners() {
        btnVerify.setOnClickListener(v -> handleVerify());
        tvResend.setOnClickListener(v -> handleResendOtp());
        btnBack.setOnClickListener(v -> finish());
    }

    private void startTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(OTP_TIMEOUT_MS, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = millisUntilFinished / 60000;
                long seconds = (millisUntilFinished % 60000) / 1000;
                tvTimer.setText(String.format("Mã hết hạn sau: %02d:%02d", minutes, seconds));
            }

            @Override
            public void onFinish() {
                tvTimer.setText("Mã OTP đã hết hạn");
                tvResend.setEnabled(true);
            }
        }.start();
    }

    private void handleVerify() {
        String otpCode = getOtpCode();

        if (otpCode.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mã OTP", Toast.LENGTH_SHORT).show();
            otpDigits[0].requestFocus();
            return;
        }

        if (otpCode.length() != 6) {
            Toast.makeText(this, "Mã OTP phải có 6 chữ số", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        // Step 1: Verify OTP
        OtpVerifyRequest request = new OtpVerifyRequest(email, otpCode);
        apiService.verifyOtp(request).enqueue(new Callback<OtpResponse>() {
            @Override
            public void onResponse(Call<OtpResponse> call, Response<OtpResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    // Step 2: Mark user as verified
                    verifyUserAccount();
                } else {
                    showLoading(false);
                    Toast.makeText(OtpVerifyActivity.this,
                            "Mã OTP không đúng hoặc đã hết hạn", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<OtpResponse> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Verify OTP error: " + t.getMessage(), t);
                Toast.makeText(OtpVerifyActivity.this,
                        "Lỗi kết nối. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void verifyUserAccount() {
        if (userId == -1) {
            showLoading(false);
            Toast.makeText(this, "Xác thực thành công!", Toast.LENGTH_SHORT).show();
            navigateToLogin();
            return;
        }

        apiService.verifyUser(userId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(OtpVerifyActivity.this,
                            "Xác thực thành công! Bạn có thể đăng nhập.", Toast.LENGTH_LONG).show();
                    navigateToLogin();
                } else {
                    Toast.makeText(OtpVerifyActivity.this,
                            "Có lỗi xảy ra. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Verify user error: " + t.getMessage(), t);
                Toast.makeText(OtpVerifyActivity.this,
                        "Lỗi kết nối. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleResendOtp() {
        showLoading(true);
        tvResend.setEnabled(false);

        OtpRequest request = new OtpRequest(email);
        apiService.generateOtp(request).enqueue(new Callback<OtpResponse>() {
            @Override
            public void onResponse(Call<OtpResponse> call, Response<OtpResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(OtpVerifyActivity.this,
                            "Đã gửi lại mã OTP", Toast.LENGTH_SHORT).show();
                    startTimer();
                    clearOtpInputs();
                } else {
                    String msg = "Không thể gửi lại OTP";
                    if (response.body() != null) {
                        msg = response.body().getMessage();
                    }
                    Toast.makeText(OtpVerifyActivity.this, msg, Toast.LENGTH_SHORT).show();
                    tvResend.setEnabled(true);
                }
            }

            @Override
            public void onFailure(Call<OtpResponse> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Resend OTP error: " + t.getMessage(), t);
                Toast.makeText(OtpVerifyActivity.this,
                        "Lỗi kết nối. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                tvResend.setEnabled(true);
            }
        });
    }

    private void showLoading(boolean show) {
        btnVerify.setEnabled(!show);
        for (EditText digit : otpDigits) {
            digit.setEnabled(!show);
        }
        tvResend.setEnabled(!show);

        if (show) {
            btnVerify.setText("Đang xác thực...");
        } else {
            btnVerify.setText("Xác thực");
        }
    }

    private void navigateToLogin() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
