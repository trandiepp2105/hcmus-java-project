package com.hotello.androidclient.ui.activity;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.R;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText emailEditText;
    private Button submitButton;
    private ImageButton backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        emailEditText = findViewById(R.id.etEmail);
        submitButton = findViewById(R.id.btnSubmit);
        backButton = findViewById(R.id.btnBack);
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());
        submitButton.setOnClickListener(v -> handleSubmit());
    }

    private void handleSubmit() {
        String email = emailEditText.getText().toString().trim();

        if (!validateEmail(email)) {
            return;
        }

        // TODO: Call API to send reset password email
        showEmailSentDialog(email);
    }

    private boolean validateEmail(String email) {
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

        return true;
    }

    private void showEmailSentDialog(String email) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_email_sent);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);
        dialog.show();

        // Auto dismiss after 3 seconds and navigate to OTP
        new Handler().postDelayed(() -> {
            dialog.dismiss();
            navigateToOTP(email);
        }, 3000);
    }

    private void navigateToOTP(String email) {
        Intent intent = new Intent(this, OTPActivity.class);
        intent.putExtra("email", email);
        intent.putExtra("from", "forgot_password");
        startActivity(intent);
    }
}
