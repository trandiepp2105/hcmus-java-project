package com.hotello.androidclient.ui.activity;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Activity to select special requests for booking
 */
public class SpecialRequestActivity extends AppCompatActivity {

    public static final String EXTRA_SPECIAL_REQUESTS = "special_requests";
    public static final String EXTRA_CHECK_IN_TIME = "check_in_time";
    public static final String EXTRA_CHECK_OUT_TIME = "check_out_time";
    public static final String EXTRA_OTHER_REQUEST = "other_request";

    public static final int RESULT_REQUESTS_SAVED = 300;

    // Checkboxes
    private CheckBox cbNonSmoking;
    private CheckBox cbConnectingRoom;
    private CheckBox cbHighFloor;
    private CheckBox cbOther;
    private CheckBox cbCheckInTime;
    private CheckBox cbCheckOutTime;

    // Expandable sections
    private LinearLayout layoutOtherInput;
    private LinearLayout layoutCheckInTime;
    private LinearLayout layoutCheckOutTime;

    // Input fields
    private EditText etOther;
    private TextView tvOtherCount;
    private TextView tvCheckInTime;
    private TextView tvCheckOutTime;

    // Buttons
    private Button btnReset;
    private Button btnSave;
    private ImageView btnClose;

    // Time values
    private int checkInHour = 14;
    private int checkInMinute = 0;
    private int checkOutHour = 12;
    private int checkOutMinute = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_special_request);

        initializeViews();
        setupListeners();
        loadExistingData();
    }

    private void initializeViews() {
        // Checkboxes
        cbNonSmoking = findViewById(R.id.cb_non_smoking);
        cbConnectingRoom = findViewById(R.id.cb_connecting_room);
        cbHighFloor = findViewById(R.id.cb_high_floor);
        cbOther = findViewById(R.id.cb_other);
        cbCheckInTime = findViewById(R.id.cb_check_in_time);
        cbCheckOutTime = findViewById(R.id.cb_check_out_time);

        // Expandable sections
        layoutOtherInput = findViewById(R.id.layout_other_input);
        layoutCheckInTime = findViewById(R.id.layout_check_in_time);
        layoutCheckOutTime = findViewById(R.id.layout_check_out_time);

        // Input fields
        etOther = findViewById(R.id.et_other);
        tvOtherCount = findViewById(R.id.tv_other_count);
        tvCheckInTime = findViewById(R.id.tv_check_in_time);
        tvCheckOutTime = findViewById(R.id.tv_check_out_time);

        // Buttons
        btnReset = findViewById(R.id.btn_reset);
        btnSave = findViewById(R.id.btn_save);
        btnClose = findViewById(R.id.btn_close);
    }

    private void setupListeners() {
        btnClose.setOnClickListener(v -> finish());

        btnReset.setOnClickListener(v -> resetAll());

        btnSave.setOnClickListener(v -> saveAndFinish());

        // Toggle expandable sections
        cbOther.setOnCheckedChangeListener((buttonView, isChecked) -> {
            layoutOtherInput.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        cbCheckInTime.setOnCheckedChangeListener((buttonView, isChecked) -> {
            layoutCheckInTime.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        cbCheckOutTime.setOnCheckedChangeListener((buttonView, isChecked) -> {
            layoutCheckOutTime.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        // Other text counter
        etOther.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                tvOtherCount.setText(s.length() + "/100");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Time pickers
        tvCheckInTime.setOnClickListener(v -> showTimePicker(true));
        tvCheckOutTime.setOnClickListener(v -> showTimePicker(false));
    }

    private void loadExistingData() {
        Intent intent = getIntent();
        if (intent != null) {
            ArrayList<String> requests = intent.getStringArrayListExtra(EXTRA_SPECIAL_REQUESTS);
            if (requests != null) {
                cbNonSmoking.setChecked(requests.contains("non_smoking"));
                cbConnectingRoom.setChecked(requests.contains("connecting_room"));
                cbHighFloor.setChecked(requests.contains("high_floor"));
                cbCheckInTime.setChecked(requests.contains("check_in_time"));
                cbCheckOutTime.setChecked(requests.contains("check_out_time"));
            }

            String checkInTime = intent.getStringExtra(EXTRA_CHECK_IN_TIME);
            if (checkInTime != null && !checkInTime.isEmpty()) {
                tvCheckInTime.setText(checkInTime);
                String[] parts = checkInTime.split(":");
                if (parts.length == 2) {
                    checkInHour = Integer.parseInt(parts[0]);
                    checkInMinute = Integer.parseInt(parts[1]);
                }
            }

            String checkOutTime = intent.getStringExtra(EXTRA_CHECK_OUT_TIME);
            if (checkOutTime != null && !checkOutTime.isEmpty()) {
                tvCheckOutTime.setText(checkOutTime);
                String[] parts = checkOutTime.split(":");
                if (parts.length == 2) {
                    checkOutHour = Integer.parseInt(parts[0]);
                    checkOutMinute = Integer.parseInt(parts[1]);
                }
            }

            String otherRequest = intent.getStringExtra(EXTRA_OTHER_REQUEST);
            if (otherRequest != null && !otherRequest.isEmpty()) {
                cbOther.setChecked(true);
                etOther.setText(otherRequest);
            }
        }
    }

    private void showTimePicker(boolean isCheckIn) {
        int hour = isCheckIn ? checkInHour : checkOutHour;
        int minute = isCheckIn ? checkInMinute : checkOutMinute;

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minuteOfHour) -> {
                    String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfHour);
                    if (isCheckIn) {
                        checkInHour = hourOfDay;
                        checkInMinute = minuteOfHour;
                        tvCheckInTime.setText(time);
                    } else {
                        checkOutHour = hourOfDay;
                        checkOutMinute = minuteOfHour;
                        tvCheckOutTime.setText(time);
                    }
                },
                hour,
                minute,
                true // 24 hour format
        );
        dialog.show();
    }

    private void resetAll() {
        cbNonSmoking.setChecked(false);
        cbConnectingRoom.setChecked(false);
        cbHighFloor.setChecked(false);
        cbOther.setChecked(false);
        cbCheckInTime.setChecked(false);
        cbCheckOutTime.setChecked(false);

        etOther.setText("");
        tvCheckInTime.setText("14:00");
        tvCheckOutTime.setText("12:00");

        checkInHour = 14;
        checkInMinute = 0;
        checkOutHour = 12;
        checkOutMinute = 0;
    }

    private void saveAndFinish() {
        // Build JSON using SpecialRequests DTO
        com.hotello.androidclient.dto.booking.SpecialRequests specialRequests = new com.hotello.androidclient.dto.booking.SpecialRequests();

        // Only set fields that are checked/filled
        if (cbNonSmoking.isChecked()) {
            specialRequests.setNonSmoking(true);
        }
        if (cbConnectingRoom.isChecked()) {
            specialRequests.setConnectingRooms(true);
        }
        if (cbHighFloor.isChecked()) {
            specialRequests.setHighFloor(true);
        }
        if (cbCheckInTime.isChecked()) {
            specialRequests.setCheckInTime(tvCheckInTime.getText().toString());
        }
        if (cbCheckOutTime.isChecked()) {
            specialRequests.setCheckOutTime(tvCheckOutTime.getText().toString());
        }
        if (cbOther.isChecked() && !etOther.getText().toString().trim().isEmpty()) {
            specialRequests.setOtherRequests(etOther.getText().toString().trim());
        }

        // Serialize to JSON
        com.google.gson.Gson gson = new com.google.gson.Gson();
        String jsonString = gson.toJson(specialRequests);

        // Build display text for UI (Vietnamese)
        ArrayList<String> displayRequests = new ArrayList<>();
        if (cbNonSmoking.isChecked())
            displayRequests.add("Phòng không hút thuốc");
        if (cbConnectingRoom.isChecked())
            displayRequests.add("Phòng liên thông");
        if (cbHighFloor.isChecked())
            displayRequests.add("Tầng lầu");
        if (cbCheckInTime.isChecked())
            displayRequests.add("Nhận phòng: " + tvCheckInTime.getText().toString());
        if (cbCheckOutTime.isChecked())
            displayRequests.add("Trả phòng: " + tvCheckOutTime.getText().toString());
        if (cbOther.isChecked() && !etOther.getText().toString().trim().isEmpty()) {
            displayRequests.add("Ghi chú: " + etOther.getText().toString().trim());
        }

        Intent resultIntent = new Intent();
        resultIntent.putStringArrayListExtra(EXTRA_SPECIAL_REQUESTS, displayRequests); // For display only
        resultIntent.putExtra("SPECIAL_REQUESTS_JSON", jsonString); // JSON for backend
        resultIntent.putExtra(EXTRA_CHECK_IN_TIME, tvCheckInTime.getText().toString());
        resultIntent.putExtra(EXTRA_CHECK_OUT_TIME, tvCheckOutTime.getText().toString());
        resultIntent.putExtra(EXTRA_OTHER_REQUEST, etOther.getText().toString().trim());

        setResult(RESULT_REQUESTS_SAVED, resultIntent);
        finish();
    }

    /**
     * Build display text for selected requests
     */
    public static String buildDisplayText(List<String> requests, String checkInTime, String checkOutTime) {
        if (requests == null || requests.isEmpty())
            return "";
        return String.join("\n", requests);
    }
}
