package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.booking.BookingItemRequest;
import com.hotello.androidclient.dto.booking.BookingRequest;
import com.hotello.androidclient.dto.booking.BookingResponse;
import com.hotello.androidclient.dto.payment.VietQRRequest;
import com.hotello.androidclient.dto.payment.VietQRResponse;
import com.hotello.androidclient.dto.response.ApiResponse;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;
import com.hotello.androidclient.utils.TokenManager;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QRPaymentActivity extends AppCompatActivity {

    private static final String TAG = "QRPaymentActivity";
    private static final long TEST_AMOUNT = 10000L; // 10,000 VND for testing

    private TextView tvFinalPrice;
    private TextView tvTimer;
    private TextView tvPaymentDeadline;
    private TextView tvBankName;
    private TextView tvAccountInfo;
    private ImageView btnBack;
    private ImageView ivQrCode;
    private Button btnConfirmPayment;
    private ProgressBar progressBar;

    private ApiService apiService;
    private CountDownTimer countDownTimer;

    // Booking data from intent
    private String hotelName;
    private int partnerId;
    private String hotelImageUrl;
    private String checkInDate;
    private String checkOutDate;
    private String checkInTime;
    private String checkOutTime;
    private long totalPrice;
    private long roomPrice;
    private int roomTypeId;
    private int roomQuantity = 1;
    private String roomTypeName;
    private String guestName;
    private String guestPhone;
    private String guestEmail;
    private String specialRequests;

    private String generatedOrderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_payment);

        apiService = ApiClient.getInstance().getApiService();

        initializeViews();
        extractIntentData();
        setupListeners();
        displayData();
        generateQRCode();
        startCountdownTimer();
    }

    private void initializeViews() {
        tvFinalPrice = findViewById(R.id.tv_final_price);
        tvTimer = findViewById(R.id.tv_timer);
        tvPaymentDeadline = findViewById(R.id.tv_payment_deadline);
        tvBankName = findViewById(R.id.tv_bank_name);
        tvAccountInfo = findViewById(R.id.tv_account_info);
        btnBack = findViewById(R.id.btn_back);
        ivQrCode = findViewById(R.id.iv_qr_code);
        btnConfirmPayment = findViewById(R.id.btn_confirm_payment);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void extractIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            hotelName = intent.getStringExtra("HOTEL_NAME");
            partnerId = intent.getIntExtra("PARTNER_ID", 0);
            hotelImageUrl = intent.getStringExtra("HOTEL_IMAGE_URL");
            checkInDate = intent.getStringExtra("CHECK_IN_DATE");
            checkOutDate = intent.getStringExtra("CHECK_OUT_DATE");
            checkInTime = intent.getStringExtra("CHECK_IN_TIME");
            checkOutTime = intent.getStringExtra("CHECK_OUT_TIME");
            totalPrice = intent.getLongExtra("TOTAL_PRICE", 0);
            roomPrice = intent.getLongExtra("ROOM_PRICE", 0);
            roomTypeId = intent.getIntExtra("ROOM_TYPE_ID", 0);
            roomQuantity = intent.getIntExtra("ROOM_QUANTITY", 1);
            roomTypeName = intent.getStringExtra("ROOM_TYPE_NAME");
            guestName = intent.getStringExtra("GUEST_NAME");
            guestPhone = intent.getStringExtra("GUEST_PHONE");
            guestEmail = intent.getStringExtra("GUEST_EMAIL");
            // Get JSON for backend API, fallback to display text for backward compatibility
            specialRequests = intent.getStringExtra("SPECIAL_REQUESTS_JSON");
            if (specialRequests == null || specialRequests.isEmpty()) {
                specialRequests = intent.getStringExtra("SPECIAL_REQUESTS");
            }
        }

        // Generate order ID
        generatedOrderId = "HTL" + System.currentTimeMillis();
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnConfirmPayment != null) {
            btnConfirmPayment.setOnClickListener(v -> confirmPayment());
        }
    }

    private void displayData() {
        NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

        // Display total price (real amount, not test amount)
        if (tvFinalPrice != null) {
            tvFinalPrice.setText(currencyFormat.format(totalPrice) + " VND");
        }

        // Display payment deadline (30 minutes from now)
        if (tvPaymentDeadline != null) {
            java.util.Calendar deadline = java.util.Calendar.getInstance();
            deadline.add(java.util.Calendar.MINUTE, 30);
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.getDefault());
            tvPaymentDeadline.setText(sdf.format(deadline.getTime()));
        }
    }

    private void generateQRCode() {
        showLoading(true);

        // Create request with TEST_AMOUNT (10,000 VND) for demo
        VietQRRequest request = new VietQRRequest(
                TEST_AMOUNT,
                generatedOrderId,
                "Thanh toan dat phong " + (hotelName != null ? hotelName : "Hotello"));

        apiService.generateVietQR(request).enqueue(new Callback<ApiResponse<VietQRResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<VietQRResponse>> call,
                    Response<ApiResponse<VietQRResponse>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    VietQRResponse qrResponse = response.body().getData();
                    displayQRCode(qrResponse);
                } else {
                    Toast.makeText(QRPaymentActivity.this,
                            "Không thể tạo mã QR. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Generate QR failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<VietQRResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(QRPaymentActivity.this,
                        "Lỗi kết nối. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Generate QR API error", t);
            }
        });
    }

    private void displayQRCode(VietQRResponse qrResponse) {
        // Load QR image using Glide
        if (ivQrCode != null && qrResponse.getQrUrl() != null) {
            Glide.with(this)
                    .load(qrResponse.getQrUrl())
                    .placeholder(R.drawable.img_qr_placholder)
                    .error(R.drawable.img_qr_placholder)
                    .into(ivQrCode);
        }

        // Display bank info
        if (tvBankName != null) {
            tvBankName.setText(qrResponse.getBankName() != null ? qrResponse.getBankName() : "Agribank");
        }

        if (tvAccountInfo != null) {
            String accountInfo = qrResponse.getAccountName() + " - " + qrResponse.getAccountNo();
            tvAccountInfo.setText(accountInfo);
        }
    }

    private void startCountdownTimer() {
        // 30 minutes countdown
        long durationMs = 30 * 60 * 1000;

        countDownTimer = new CountDownTimer(durationMs, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long hours = millisUntilFinished / (1000 * 60 * 60);
                long minutes = (millisUntilFinished % (1000 * 60 * 60)) / (1000 * 60);
                long seconds = (millisUntilFinished % (1000 * 60)) / 1000;

                String timeStr = String.format(Locale.getDefault(), "%02d : %02d : %02d", hours, minutes, seconds);
                if (tvTimer != null) {
                    tvTimer.setText(timeStr);
                }
            }

            @Override
            public void onFinish() {
                if (tvTimer != null) {
                    tvTimer.setText("Hết thời gian");
                    tvTimer.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                }
                Toast.makeText(QRPaymentActivity.this,
                        "Thời gian thanh toán đã hết. Vui lòng thử lại.", Toast.LENGTH_LONG).show();
            }
        };
        countDownTimer.start();
    }

    private void confirmPayment() {
        btnConfirmPayment.setEnabled(false);
        btnConfirmPayment.setText("Đang xử lý...");

        createBooking();
    }

    private void createBooking() {
        TokenManager tokenManager = TokenManager.getInstance();
        int userId = tokenManager.getUserId();

        if (userId <= 0) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            btnConfirmPayment.setEnabled(true);
            btnConfirmPayment.setText("Đã thanh toán");
            return;
        }

        // Build booking request with REAL total amount
        BookingRequest request = new BookingRequest();
        request.setUserId(userId);
        request.setPartnerId(partnerId);
        request.setPaymentMethodId(2); // VietQR payment method ID
        request.setTotalAmount(String.valueOf(totalPrice)); // Real total, not test amount
        request.setGuestName(guestName != null ? guestName : tokenManager.getUserName());
        request.setGuestPhone(guestPhone != null ? guestPhone : tokenManager.getUserPhone());
        request.setGuestEmail(guestEmail != null ? guestEmail : tokenManager.getUserEmail());

        // Build booking items
        List<BookingItemRequest> items = new ArrayList<>();
        BookingItemRequest item = new BookingItemRequest();
        item.setRoomId(roomTypeId);
        item.setCheckIn(formatDateForApi(checkInDate));
        item.setCheckOut(formatDateForApi(checkOutDate));
        item.setQuantity(roomQuantity);
        item.setPrice(String.valueOf(roomPrice));
        item.setSpecialRequests(specialRequests);
        items.add(item);
        request.setItems(items);

        // Call API
        apiService.createBooking(request).enqueue(new Callback<ApiResponse<BookingResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<BookingResponse>> call,
                    Response<ApiResponse<BookingResponse>> response) {
                btnConfirmPayment.setEnabled(true);
                btnConfirmPayment.setText("Đã thanh toán");

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    BookingResponse booking = response.body().getData();
                    navigateToConfirmation(booking);
                } else {
                    Toast.makeText(QRPaymentActivity.this,
                            "Đặt phòng thất bại. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Booking failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<BookingResponse>> call, Throwable t) {
                btnConfirmPayment.setEnabled(true);
                btnConfirmPayment.setText("Đã thanh toán");
                Toast.makeText(QRPaymentActivity.this,
                        "Lỗi kết nối. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Booking API error", t);
            }
        });
    }

    private String formatDateForApi(String displayDate) {
        if (displayDate == null || displayDate.isEmpty()) {
            return null;
        }

        try {
            // Remove day of week prefix like "CN, " or "Th 2, " etc.
            String dateOnly = displayDate;
            if (displayDate.contains(", ")) {
                dateOnly = displayDate.substring(displayDate.indexOf(", ") + 2);
            }

            // Remove time suffix like " (14:00)"
            if (dateOnly.contains(" (")) {
                dateOnly = dateOnly.substring(0, dateOnly.indexOf(" ("));
            }

            // Parse "04 thg 1 2026" format
            String[] parts = dateOnly.trim().split(" ");
            if (parts.length >= 4) {
                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[2]);
                int year = Integer.parseInt(parts[3]);
                return String.format("%04d-%02d-%02d", year, month, day);
            } else if (parts.length >= 3) {
                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[2]);
                int year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
                return String.format("%04d-%02d-%02d", year, month, day);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing date: " + displayDate, e);
        }

        // Fallback: return today's date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    private void navigateToConfirmation(BookingResponse booking) {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        Intent intent = new Intent(this, BookingConfirmationActivity.class);
        intent.putExtra("BOOKING_CODE", booking.getBookingCode());
        intent.putExtra("BOOKING_ID", booking.getBookingId());
        intent.putExtra("HOTEL_NAME", hotelName);
        intent.putExtra("PARTNER_ID", partnerId);
        intent.putExtra("HOTEL_IMAGE_URL", hotelImageUrl);
        intent.putExtra("GUEST_NAME", guestName != null ? guestName : booking.getGuestName());
        intent.putExtra("CHECK_IN_DATE", checkInDate);
        intent.putExtra("CHECK_OUT_DATE", checkOutDate);
        intent.putExtra("CHECK_IN_TIME", checkInTime);
        intent.putExtra("CHECK_OUT_TIME", checkOutTime);
        intent.putExtra("ROOM_TYPE_NAME", roomTypeName);
        intent.putExtra("ROOM_QUANTITY", roomQuantity);
        intent.putExtra("TOTAL_PRICE", String.valueOf(totalPrice));
        intent.putExtra("SPECIAL_REQUESTS", specialRequests);
        intent.putExtra("PAYMENT_METHOD", "VietQR");

        // Clear back stack
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (ivQrCode != null) {
            ivQrCode.setVisibility(show ? View.GONE : View.VISIBLE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
