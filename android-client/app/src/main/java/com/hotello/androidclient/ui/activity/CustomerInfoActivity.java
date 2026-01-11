package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.R;
import com.hotello.androidclient.utils.TokenManager;

/**
 * Activity để cập nhật thông tin liên hệ của khách hàng
 */
public class CustomerInfoActivity extends AppCompatActivity {

    public static final String EXTRA_CONTACT_NAME = "contact_name";
    public static final String EXTRA_CONTACT_EMAIL = "contact_email";
    public static final String EXTRA_CONTACT_PHONE = "contact_phone";
    public static final String EXTRA_CONTACT_COUNTRY_CODE = "contact_country_code";

    public static final int RESULT_CONTACT_UPDATED = 100;

    private EditText etFullName;
    private EditText etPhone;
    private EditText etEmail;
    private TextView tvCountryCode;
    private LinearLayout layoutCountryCode;
    private Button btnSave;
    private ImageView btnClose;

    private String selectedDialCode = "+84";

    private ActivityResultLauncher<Intent> countryPickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_infor_page);

        // Initialize country picker launcher
        countryPickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == CountryPickerActivity.RESULT_COUNTRY_SELECTED) {
                        Intent data = result.getData();
                        if (data != null) {
                            selectedDialCode = data.getStringExtra(CountryPickerActivity.EXTRA_SELECTED_DIAL_CODE);
                            if (tvCountryCode != null && selectedDialCode != null) {
                                tvCountryCode.setText(selectedDialCode);
                            }
                        }
                    }
                });

        initializeViews();
        loadExistingData();
        setupListeners();
    }

    private void initializeViews() {
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        tvCountryCode = findViewById(R.id.tvCountryCode);
        layoutCountryCode = findViewById(R.id.layout_country_code);
        btnSave = findViewById(R.id.btnSave);
        btnClose = findViewById(R.id.btnClose);
    }

    private void loadExistingData() {
        // Load data from intent extras first (passed from OrderActivity)
        Intent intent = getIntent();
        if (intent != null) {
            String name = intent.getStringExtra(EXTRA_CONTACT_NAME);
            String email = intent.getStringExtra(EXTRA_CONTACT_EMAIL);
            String phone = intent.getStringExtra(EXTRA_CONTACT_PHONE);
            String countryCode = intent.getStringExtra(EXTRA_CONTACT_COUNTRY_CODE);

            if (name != null && !name.isEmpty()) {
                etFullName.setText(name);
            }
            if (email != null && !email.isEmpty()) {
                etEmail.setText(email);
            }
            if (phone != null && !phone.isEmpty()) {
                etPhone.setText(phone);
            }
            if (countryCode != null && !countryCode.isEmpty()) {
                selectedDialCode = countryCode;
                tvCountryCode.setText(countryCode);
            }
        }

        // If no data from intent, load from TokenManager
        if (etFullName.getText().toString().isEmpty() ||
                etEmail.getText().toString().isEmpty()) {
            try {
                TokenManager tokenManager = TokenManager.getInstance();

                if (etFullName.getText().toString().isEmpty()) {
                    String userName = tokenManager.getUserName();
                    if (userName != null) {
                        etFullName.setText(capitalizeWords(userName));
                    }
                }

                if (etEmail.getText().toString().isEmpty()) {
                    String userEmail = tokenManager.getUserEmail();
                    if (userEmail != null) {
                        etEmail.setText(userEmail);
                    }
                }

                if (etPhone.getText().toString().isEmpty()) {
                    String userPhone = tokenManager.getUserPhone();
                    if (userPhone != null) {
                        etPhone.setText(userPhone);
                    }
                }
            } catch (IllegalStateException e) {
                // TokenManager not initialized
            }
        }
    }

    private void setupListeners() {
        btnClose.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveContactInfo());

        // Country code picker
        layoutCountryCode.setOnClickListener(v -> openCountryPicker());
    }

    private void openCountryPicker() {
        Intent intent = new Intent(this, CountryPickerActivity.class);
        countryPickerLauncher.launch(intent);
    }

    private void saveContactInfo() {
        String fullName = etFullName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        // Validate
        if (fullName.isEmpty()) {
            etFullName.setError("Vui lòng nhập họ tên");
            etFullName.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError("Vui lòng nhập email");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Email không hợp lệ");
            etEmail.requestFocus();
            return;
        }

        // Return result to OrderActivity
        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_CONTACT_NAME, fullName);
        resultIntent.putExtra(EXTRA_CONTACT_EMAIL, email);
        resultIntent.putExtra(EXTRA_CONTACT_PHONE, phone);
        resultIntent.putExtra(EXTRA_CONTACT_COUNTRY_CODE, selectedDialCode);

        setResult(RESULT_CONTACT_UPDATED, resultIntent);

        Toast.makeText(this, "Đã lưu thông tin liên hệ", Toast.LENGTH_SHORT).show();
        finish();
    }

    private String capitalizeWords(String input) {
        if (input == null || input.isEmpty())
            return input;

        String[] words = input.replace(".", " ").replace("_", " ").split("\\s+");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.length() > 0) {
                if (result.length() > 0)
                    result.append(" ");
                result.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    result.append(word.substring(1).toLowerCase());
                }
            }
        }
        return result.toString();
    }
}
