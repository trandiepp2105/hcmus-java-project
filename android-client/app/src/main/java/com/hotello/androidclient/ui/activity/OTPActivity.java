package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.R;

public class OTPActivity extends AppCompatActivity {

    private TextView otpInfoText;
    private Button continueButton;
    private TextView resendButton;
    private EditText[] otpDigits;
    private String email;
    private String from;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        email = getIntent().getStringExtra("email");
        from = getIntent().getStringExtra("from");

        initializeViews();
        setupOtpInputs();
        setupClickListeners();
        updateOtpInfo();
        
        // Focus on first digit
        otpDigits[0].requestFocus();
    }

    private void initializeViews() {
        otpInfoText = findViewById(R.id.tv_otp_info);
        continueButton = findViewById(R.id.continue_button);
        resendButton = findViewById(R.id.resend_button);
        
        otpDigits = new EditText[6];
        otpDigits[0] = findViewById(R.id.otp_digit_1);
        otpDigits[1] = findViewById(R.id.otp_digit_2);
        otpDigits[2] = findViewById(R.id.otp_digit_3);
        otpDigits[3] = findViewById(R.id.otp_digit_4);
        otpDigits[4] = findViewById(R.id.otp_digit_5);
        otpDigits[5] = findViewById(R.id.otp_digit_6);
    }

    private void setupOtpInputs() {
        for (int i = 0; i < otpDigits.length; i++) {
            final int index = i;
            
            otpDigits[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1) {
                        // Move to next field
                        if (index < otpDigits.length - 1) {
                            otpDigits[index + 1].requestFocus();
                        } else {
                            // Last digit entered, hide keyboard
                            otpDigits[index].clearFocus();
                        }
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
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

    private void setupClickListeners() {
        continueButton.setOnClickListener(v -> handleContinue());
        resendButton.setOnClickListener(v -> handleResend());
    }

    private void updateOtpInfo() {
        if (email != null && !email.isEmpty()) {
            String maskedEmail = maskEmail(email);
            String infoText = "Vui lòng nhập mã số chúng tôi đã gửi cho bạn qua email " + maskedEmail + 
                            ".\nMã xác thực có giá trị trong 3 phút 00 giây";
            otpInfoText.setText(infoText);
        }
    }

    private String maskEmail(String email) {
        if (email == null || email.length() < 5) return email;
        int atIndex = email.indexOf('@');
        if (atIndex <= 0) return email;
        
        String username = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        
        if (username.length() <= 2) {
            return username.charAt(0) + "***" + domain;
        }
        
        return username.charAt(0) + "*********" + username.charAt(username.length() - 1) + domain;
    }

    private void handleContinue() {
        // Get OTP from all digits
        StringBuilder otp = new StringBuilder();
        for (EditText digit : otpDigits) {
            String value = digit.getText().toString().trim();
            if (value.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ mã OTP", Toast.LENGTH_SHORT).show();
                return;
            }
            otp.append(value);
        }
        
        // TODO: Validate OTP with backend
        // For now, simulate success
        Toast.makeText(this, "Xác thực OTP thành công", Toast.LENGTH_SHORT).show();
        
        if ("forgot_password".equals(from)) {
            navigateToCreateNewPassword();
        }
    }

    private void handleResend() {
        Toast.makeText(this, "Đã gửi lại mã OTP", Toast.LENGTH_SHORT).show();
        // TODO: Call API to resend OTP
    }

    private void navigateToCreateNewPassword() {
        Intent intent = new Intent(this, CreateNewPasswordActivity.class);
        intent.putExtra("email", email);
        startActivity(intent);
        finish();
    }
}
