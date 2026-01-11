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

public class CreateNewPasswordActivity extends AppCompatActivity {

    private EditText newPasswordEditText;
    private EditText confirmPasswordEditText;
    private Button submitButton;
    private ImageButton backButton;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_new_password);

        email = getIntent().getStringExtra("email");

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        newPasswordEditText = findViewById(R.id.etNewPassword);
        confirmPasswordEditText = findViewById(R.id.etConfirmPassword);
        submitButton = findViewById(R.id.btnSubmit);
        backButton = findViewById(R.id.btnBack);
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());
        submitButton.setOnClickListener(v -> handleSubmit());
    }

    private void handleSubmit() {
        String newPassword = newPasswordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (!validatePasswords(newPassword, confirmPassword)) {
            return;
        }

        // TODO: Call API to reset password
        showSuccessDialog();
    }

    private boolean validatePasswords(String newPassword, String confirmPassword) {
        if (newPassword.isEmpty()) {
            newPasswordEditText.setError("Mật khẩu không được để trống");
            newPasswordEditText.requestFocus();
            return false;
        }

        if (newPassword.length() < 6) {
            newPasswordEditText.setError("Mật khẩu phải có ít nhất 6 ký tự");
            newPasswordEditText.requestFocus();
            return false;
        }

        if (confirmPassword.isEmpty()) {
            confirmPasswordEditText.setError("Vui lòng xác nhận mật khẩu");
            confirmPasswordEditText.requestFocus();
            return false;
        }

        if (!newPassword.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Mật khẩu xác nhận không khớp");
            confirmPasswordEditText.requestFocus();
            return false;
        }

        return true;
    }

    private void showSuccessDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_password_reset_success);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);
        dialog.show();

        Button loginNowButton = dialog.findViewById(R.id.btnLoginNow);
        loginNowButton.setOnClickListener(v -> {
            dialog.dismiss();
            navigateToLogin();
        });
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
