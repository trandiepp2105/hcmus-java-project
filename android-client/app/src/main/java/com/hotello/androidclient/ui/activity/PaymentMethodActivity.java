package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.hotello.androidclient.R;

import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.util.Log;

import com.hotello.androidclient.dto.booking.BookingItemRequest;
import com.hotello.androidclient.dto.booking.BookingRequest;
import com.hotello.androidclient.dto.booking.BookingResponse;
import com.hotello.androidclient.dto.payment.PaymentMethodResponse;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;
import com.hotello.androidclient.dto.response.ApiResponse;
import com.hotello.androidclient.utils.TokenManager;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.Locale;

public class PaymentMethodActivity extends BaseActivity {

    private static final String TAG = "PaymentMethodActivity";

    private TextView tvHotelName;
    private TextView tvBookingDate;
    private TextView tvFinalPrice;
    private RadioGroup rgPaymentMethods;
    private Button btnPayNow;
    private ImageView btnBack;
    private TextView btnDetail;

    // Price Details Views
    private View layoutPriceDetails;
    private ImageView ivExpandPrice;
    private TextView tvRoomPriceDesc, tvTotalBasePrice, tvTaxFee, tvRefundFee, tvInsuranceFee;
    private View llRefundFeeRow, llInsuranceFeeRow;
    private boolean isPriceExpanded = false;

    // Selected payment method
    private String selectedPaymentProvider = "";

    private ApiService apiService;

    // Data from intent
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_method);

        apiService = ApiClient.getInstance().getApiService();

        initializeViews();
        extractIntentData();
        setupListeners();
        displayData();
        fetchPaymentMethods();
    }

    private void initializeViews() {
        tvHotelName = findViewById(R.id.tv_hotel_name);
        tvBookingDate = findViewById(R.id.tv_booking_date);
        tvFinalPrice = findViewById(R.id.tv_final_price);
        rgPaymentMethods = findViewById(R.id.rg_payment_methods);
        btnPayNow = findViewById(R.id.btn_pay_now);
        btnBack = findViewById(R.id.btn_back);
        btnDetail = findViewById(R.id.btn_detail);

        // Price Details
        layoutPriceDetails = findViewById(R.id.layout_price_details);
        ivExpandPrice = findViewById(R.id.iv_expand_price);
        tvRoomPriceDesc = findViewById(R.id.tv_room_price_desc);
        tvTotalBasePrice = findViewById(R.id.tv_total_base_price);
        tvTaxFee = findViewById(R.id.tv_tax_fee);
        tvRefundFee = findViewById(R.id.tv_refund_fee);
        tvInsuranceFee = findViewById(R.id.tv_insurance_fee);
        llRefundFeeRow = findViewById(R.id.ll_refund_fee_row);
        llInsuranceFeeRow = findViewById(R.id.ll_insurance_fee_row);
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

            String priceStr = intent.getStringExtra("TOTAL_PRICE");
            if (priceStr != null) {
                try {
                    totalPrice = Long.parseLong(priceStr.replaceAll("[^0-9]", ""));
                } catch (NumberFormatException e) {
                    totalPrice = 0;
                }
            }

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
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        // Listen for payment method selection changes
        rgPaymentMethods.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton selectedRb = findViewById(checkedId);
            if (selectedRb != null && selectedRb.getTag() != null) {
                selectedPaymentProvider = selectedRb.getTag().toString();
                updateButtonText();
            }
        });

        btnPayNow.setOnClickListener(v -> handlePayment());

        if (btnDetail != null) {
            btnDetail.setOnClickListener(v -> finish());
        }

        if (ivExpandPrice != null) {
            ivExpandPrice.setOnClickListener(v -> togglePriceDetails());
        }
    }

    private void updateButtonText() {
        if ("CASH".equalsIgnoreCase(selectedPaymentProvider)) {
            btnPayNow.setText("Xác nhận");
        } else {
            btnPayNow.setText("Thanh toán");
        }
    }

    private void handlePayment() {
        if ("CASH".equalsIgnoreCase(selectedPaymentProvider)) {
            createBooking();
        } else {
            // Navigate to QR payment with all booking data
            Intent intent = new Intent(PaymentMethodActivity.this, QRPaymentActivity.class);

            // Booking info
            intent.putExtra("HOTEL_NAME", hotelName);
            intent.putExtra("PARTNER_ID", partnerId);
            intent.putExtra("HOTEL_IMAGE_URL", hotelImageUrl);
            intent.putExtra("CHECK_IN_DATE", checkInDate);
            intent.putExtra("CHECK_OUT_DATE", checkOutDate);
            intent.putExtra("CHECK_IN_TIME", checkInTime);
            intent.putExtra("CHECK_OUT_TIME", checkOutTime);
            intent.putExtra("TOTAL_PRICE", totalPrice);
            intent.putExtra("ROOM_PRICE", roomPrice);
            intent.putExtra("ROOM_TYPE_ID", roomTypeId);
            intent.putExtra("ROOM_QUANTITY", roomQuantity);
            intent.putExtra("ROOM_TYPE_NAME", roomTypeName);

            // Guest info
            intent.putExtra("GUEST_NAME", guestName);
            intent.putExtra("GUEST_PHONE", guestPhone);
            intent.putExtra("GUEST_EMAIL", guestEmail);
            intent.putExtra("SPECIAL_REQUESTS", specialRequests);

            startActivity(intent);
        }
    }

    private void createBooking() {
        btnPayNow.setEnabled(false);
        btnPayNow.setText("Đang xử lý...");

        // Get user ID from TokenManager
        TokenManager tokenManager = TokenManager.getInstance();
        int userId = tokenManager.getUserId();

        if (userId <= 0) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            btnPayNow.setEnabled(true);
            updateButtonText();
            return;
        }

        // Build booking request
        BookingRequest request = new BookingRequest();
        request.setUserId(userId);
        request.setPartnerId(partnerId);
        request.setPaymentMethodId(1); // CASH payment method ID
        request.setTotalAmount(String.valueOf(totalPrice));
        request.setGuestName(guestName != null ? guestName : tokenManager.getUserName());
        request.setGuestPhone(guestPhone != null ? guestPhone : tokenManager.getUserPhone());
        request.setGuestEmail(guestEmail != null ? guestEmail : tokenManager.getUserEmail());

        // Build booking items
        List<BookingItemRequest> items = new ArrayList<>();
        BookingItemRequest item = new BookingItemRequest();
        item.setRoomId(roomTypeId); // Using roomTypeId as roomId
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
                btnPayNow.setEnabled(true);
                updateButtonText();

                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    BookingResponse booking = response.body().getData();
                    navigateToConfirmation(booking);
                } else {
                    Toast.makeText(PaymentMethodActivity.this,
                            "Đặt phòng thất bại. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Booking failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<BookingResponse>> call, Throwable t) {
                btnPayNow.setEnabled(true);
                updateButtonText();
                Toast.makeText(PaymentMethodActivity.this,
                        "Lỗi kết nối. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Booking API error", t);
            }
        });
    }

    private String formatDateForApi(String displayDate) {
        // Convert from display format (e.g., "CN, 04 thg 1 2026 (14:00)") to API format
        // (yyyy-MM-dd)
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
                // parts[1] = "thg"
                int month = Integer.parseInt(parts[2]);
                int year = Integer.parseInt(parts[3]);
                return String.format("%04d-%02d-%02d", year, month, day);
            } else if (parts.length >= 3) {
                // Handle "04 thg 1" format (no year) - assume current year
                int day = Integer.parseInt(parts[0]);
                int month = Integer.parseInt(parts[2]);
                int year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
                return String.format("%04d-%02d-%02d", year, month, day);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing date: " + displayDate, e);
        }

        // Fallback: return today's date
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new java.util.Date());
    }

    private void navigateToConfirmation(BookingResponse booking) {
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

        // Clear back stack
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void displayData() {
        if (hotelName != null) {
            tvHotelName.setText(hotelName);
        }

        if (checkInDate != null && checkOutDate != null) {
            String shortCheckIn = checkInDate.replaceAll("\\s\\d{4}", "");
            String shortCheckOut = checkOutDate.replaceAll("\\s\\d{4}", "");
            tvBookingDate.setText(shortCheckIn + " - " + shortCheckOut);
        }

        // Price Details Binding
        long taxFee = getIntent().getLongExtra("TAX_FEE", 0);
        long refundFee = getIntent().getLongExtra("REFUND_FEE", 0);
        long insuranceFee = getIntent().getLongExtra("INSURANCE_FEE", 0);

        NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));

        if (roomTypeName != null) {
            tvRoomPriceDesc.setText("(" + roomQuantity + "x) " + roomTypeName);
        } else if (hotelName != null) {
            tvRoomPriceDesc.setText("(1x) " + hotelName);
        }
        tvTotalBasePrice.setText(currencyFormat.format(roomPrice) + " VND");
        tvTaxFee.setText(currencyFormat.format(taxFee) + " VND");

        if (refundFee > 0) {
            llRefundFeeRow.setVisibility(View.VISIBLE);
            tvRefundFee.setText(currencyFormat.format(refundFee) + " VND");
        } else {
            llRefundFeeRow.setVisibility(View.GONE);
        }

        if (insuranceFee > 0) {
            llInsuranceFeeRow.setVisibility(View.VISIBLE);
            tvInsuranceFee.setText(currencyFormat.format(insuranceFee) + " VND");
        } else {
            llInsuranceFeeRow.setVisibility(View.GONE);
        }

        tvFinalPrice.setText(currencyFormat.format(totalPrice) + " VND");
    }

    private void fetchPaymentMethods() {
        apiService.getPaymentMethods().enqueue(new Callback<List<PaymentMethodResponse>>() {
            @Override
            public void onResponse(Call<List<PaymentMethodResponse>> call,
                    Response<List<PaymentMethodResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<PaymentMethodResponse> methods = response.body();
                    displayPaymentMethods(methods);
                } else {
                    Toast.makeText(PaymentMethodActivity.this, "Failed to load payment methods", Toast.LENGTH_SHORT)
                            .show();
                }
            }

            @Override
            public void onFailure(Call<List<PaymentMethodResponse>> call, Throwable t) {
                Toast.makeText(PaymentMethodActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error fetching payment methods", t);
            }
        });
    }

    private void displayPaymentMethods(List<PaymentMethodResponse> methods) {
        rgPaymentMethods.removeAllViews();

        for (PaymentMethodResponse method : methods) {
            if (!method.getIsActive())
                continue;

            RadioButton rb = new RadioButton(this);
            rb.setText(method.getName());
            rb.setTag(method.getProvider());
            rb.setId(View.generateViewId());
            rb.setPadding(16, 16, 16, 16);

            if (method.getIsDefault()) {
                rb.setChecked(true);
                selectedPaymentProvider = method.getProvider();
                updateButtonText();
            }

            rgPaymentMethods.addView(rb);
        }
    }

    private void togglePriceDetails() {
        if (isPriceExpanded) {
            layoutPriceDetails.setVisibility(View.GONE);
            ivExpandPrice.animate().rotation(0).setDuration(200).start();
        } else {
            layoutPriceDetails.setVisibility(View.VISIBLE);
            ivExpandPrice.animate().rotation(180).setDuration(200).start();
        }
        isPriceExpanded = !isPriceExpanded;
    }
}
