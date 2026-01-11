package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.R;
import com.hotello.androidclient.utils.TokenManager;
import com.google.android.material.card.MaterialCardView;

import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;
import com.hotello.androidclient.dto.booking.PriceCalculationRequest;
import com.hotello.androidclient.dto.booking.PriceCalculationResponse;
import com.hotello.androidclient.dto.response.ApiResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class OrderActivity extends BaseActivity {

    // Data from intent
    private String roomTypeId;
    private String roomName;
    private String hotelId;
    private String hotelName;
    private String hotelImageUrl;
    private String roomPrice;
    private String roomBasePrice;

    // Views
    private TextView tvHeaderHotelName;
    private TextView tvCardHotelName;
    private TextView tvCheckInDate;
    private TextView tvCheckOutDate;
    private TextView tvRoomTypeName;
    private ImageView btnBack;

    // Price views
    private TextView tvTotalPriceHeader;
    private TextView tvTotalPrice;
    private TextView tvRoomPriceDetail;
    private TextView tvRoomPrice;
    private TextView tvTaxFee;
    private View llRefundFeeRow;
    private TextView tvRefundFee;
    private long currentRefundFee = 0;
    private View llInsuranceFeeRow;
    private TextView tvInsuranceFee;
    private long currentInsuranceFee = 0;

    // User views
    private TextView tvUserName;
    private TextView tvUserEmail;

    // Contact views
    private TextView tvContactName;
    private TextView tvContactInfo;
    private MaterialCardView cardContactInfo;

    // Contact data (can be updated by CustomerInfoActivity)
    private String contactName;
    private String contactEmail;
    private String contactPhone;

    // Special request views
    private MaterialCardView cardSpecialRequest;
    private TextView tvSpecialRequestDetail;
    private TextView tvSpecialRequestDisclaimer;

    // Special request data
    private java.util.ArrayList<String> specialRequests = new java.util.ArrayList<>();
    private String specialCheckInTime = "14:00";
    private String specialCheckOutTime = "12:00";
    private String otherRequest = "";
    private String specialRequestsJson = "";

    // Activity result launchers
    private ActivityResultLauncher<Intent> customerInfoLauncher;
    private ActivityResultLauncher<Intent> specialRequestLauncher;

    // Extra services checkboxes
    private CheckBox cbInsurance;
    private CheckBox cbRefund;

    // Prices
    private static final long INSURANCE_PRICE = 43500;
    private static final long REFUND_PRICE = 54000;
    private long baseRoomPrice = 0;
    private long extraServicesTotal = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        // Initialize activity result launcher
        customerInfoLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == CustomerInfoActivity.RESULT_CONTACT_UPDATED) {
                        Intent data = result.getData();
                        if (data != null) {
                            contactName = data.getStringExtra(CustomerInfoActivity.EXTRA_CONTACT_NAME);
                            contactEmail = data.getStringExtra(CustomerInfoActivity.EXTRA_CONTACT_EMAIL);
                            contactPhone = data.getStringExtra(CustomerInfoActivity.EXTRA_CONTACT_PHONE);

                            // Update UI
                            updateContactInfoUI();
                        }
                    }
                });

        // Initialize special request launcher
        specialRequestLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == SpecialRequestActivity.RESULT_REQUESTS_SAVED) {
                        Intent data = result.getData();
                        if (data != null) {
                            specialRequests = data
                                    .getStringArrayListExtra(SpecialRequestActivity.EXTRA_SPECIAL_REQUESTS);
                            if (specialRequests == null)
                                specialRequests = new java.util.ArrayList<>();
                            specialCheckInTime = data.getStringExtra(SpecialRequestActivity.EXTRA_CHECK_IN_TIME);
                            specialCheckOutTime = data.getStringExtra(SpecialRequestActivity.EXTRA_CHECK_OUT_TIME);
                            otherRequest = data.getStringExtra(SpecialRequestActivity.EXTRA_OTHER_REQUEST);
                            specialRequestsJson = data.getStringExtra("SPECIAL_REQUESTS_JSON");

                            otherRequest = data.getStringExtra(SpecialRequestActivity.EXTRA_OTHER_REQUEST);

                            // Update UI
                            updateSpecialRequestUI();
                            updateHeaderDates();
                        }
                    }
                });

        // Get data from intent
        getIntentData();

        // Initialize views
        initializeViews();

        // Bind data to views
        bindData();

        // Setup listeners
        setupListeners();

        // Highlight Terms & Conditions
        highlightTermsAndConditions();
    }

    private void highlightTermsAndConditions() {
        TextView tvTerms = findViewById(R.id.tv_terms_conditions);
        if (tvTerms == null)
            return;

        String fullText = "Bằng việc chấp nhận thanh toán, bạn đã đồng ý với Điều khoản & Điều kiện, Chính sách quyền riêng tư và Quy trình hoàn tiền chỗ ở của Hotello";
        String targetText = "Điều khoản & Điều kiện, Chính sách quyền riêng tư và Quy trình hoàn tiền";

        android.text.SpannableString spannableString = new android.text.SpannableString(fullText);
        int startIndex = fullText.indexOf(targetText);

        if (startIndex != -1) {
            int endIndex = startIndex + targetText.length();
            // Blue color #2196F3
            spannableString.setSpan(
                    new android.text.style.ForegroundColorSpan(android.graphics.Color.parseColor("#2196F3")),
                    startIndex, endIndex, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            // Optional: Make it bold or clickable if requested, but user just said
            // "highlight (color blue)"
            // spannableString.setSpan(new
            // android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
            // startIndex, endIndex, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            tvTerms.setText(spannableString);
        }
    }

    private String checkInDate;
    private String checkOutDate;
    private int nights = 1;

    private void getIntentData() {
        Intent intent = getIntent();
        if (intent != null) {
            roomTypeId = intent.getStringExtra("ROOM_TYPE_ID");
            roomName = intent.getStringExtra("ROOM_NAME");
            hotelId = intent.getStringExtra("HOTEL_ID");
            hotelName = intent.getStringExtra("HOTEL_NAME");
            hotelImageUrl = intent.getStringExtra("HOTEL_IMAGE_URL");
            roomPrice = intent.getStringExtra("ROOM_PRICE");
            roomBasePrice = intent.getStringExtra("ROOM_BASE_PRICE");
            checkInDate = intent.getStringExtra("CHECK_IN_DATE");
            checkOutDate = intent.getStringExtra("CHECK_OUT_DATE");
            nights = intent.getIntExtra("NIGHTS", 1);
        }
    }

    // Extras
    public static final String EXTRA_BASE_CAPACITY = "BASE_CAPACITY";
    public static final String EXTRA_MAX_CAPACITY = "MAX_CAPACITY";
    public static final String EXTRA_ROOM_DESCRIPTION = "ROOM_DESCRIPTION";
    public static final String EXTRA_GUEST_COUNT = "GUEST_COUNT";

    private TextView tvGuestCapacity, tvBedInfo;

    private void initializeViews() {
        tvHeaderHotelName = findViewById(R.id.tv_header_hotel_name);
        tvCardHotelName = findViewById(R.id.tv_card_hotel_name);
        tvCheckInDate = findViewById(R.id.tv_check_in_date);
        tvCheckOutDate = findViewById(R.id.tv_check_out_date);
        tvRoomTypeName = findViewById(R.id.tv_room_type_name);
        btnBack = findViewById(R.id.btnBack);

        // New Views
        tvGuestCapacity = findViewById(R.id.tv_guest_capacity);
        tvBedInfo = findViewById(R.id.tv_bed_info);

        // Price views
        tvTotalPriceHeader = findViewById(R.id.tv_total_price_header);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        tvRoomPriceDetail = findViewById(R.id.tv_room_price_detail);
        tvRoomPrice = findViewById(R.id.tv_room_price);
        tvTaxFee = findViewById(R.id.tv_tax_fee);
        llRefundFeeRow = findViewById(R.id.ll_refund_fee_row);
        tvRefundFee = findViewById(R.id.tv_refund_fee);
        llInsuranceFeeRow = findViewById(R.id.ll_insurance_fee_row);
        tvInsuranceFee = findViewById(R.id.tv_insurance_fee);

        // User views
        tvUserName = findViewById(R.id.tv_user_name);
        tvUserEmail = findViewById(R.id.tv_user_email);

        // Contact views
        tvContactName = findViewById(R.id.tv_contact_name);
        tvContactInfo = findViewById(R.id.tv_contact_info);
        cardContactInfo = findViewById(R.id.card_contact_info);

        // Special request views
        cardSpecialRequest = findViewById(R.id.card_special_request);
        tvSpecialRequestDetail = findViewById(R.id.tv_special_request_detail);
        tvSpecialRequestDisclaimer = findViewById(R.id.tv_special_request_disclaimer);

        // Extra services checkboxes
        cbInsurance = findViewById(R.id.cb_insurance);
        cbRefund = findViewById(R.id.cb_refund);

        // Continue Button
        Button btnContinue = findViewById(R.id.btn_continue);
        btnContinue.setOnClickListener(v -> navigateToReview());
    }

    private void navigateToReview() {
        // Validate contact info
        if (contactName == null || contactName.trim().isEmpty() ||
                contactPhone == null || contactPhone.trim().isEmpty()) {
            Toast.makeText(this, "Vui lòng xác nhận lại thông tin liên hệ", Toast.LENGTH_SHORT).show();
            openCustomerInfoActivity();
            return;
        }

        Intent intent = new Intent(this, BookingReviewActivity.class);
        intent.putExtra(BookingReviewActivity.EXTRA_HOTEL_NAME, hotelName);
        intent.putExtra("HOTEL_IMAGE_URL", hotelImageUrl);
        intent.putExtra(BookingReviewActivity.EXTRA_ROOM_NAME, roomName);
        intent.putExtra(BookingReviewActivity.EXTRA_CHECK_IN_DATE, tvCheckInDate.getText().toString());
        intent.putExtra(BookingReviewActivity.EXTRA_CHECK_OUT_DATE, tvCheckOutDate.getText().toString());

        // Pass new extras
        intent.putExtra(EXTRA_BASE_CAPACITY, getIntent().getIntExtra(EXTRA_BASE_CAPACITY, 2));
        intent.putExtra(EXTRA_MAX_CAPACITY, getIntent().getIntExtra(EXTRA_MAX_CAPACITY, 4));
        intent.putExtra(EXTRA_GUEST_COUNT, getIntent().getIntExtra(EXTRA_GUEST_COUNT, 2));
        intent.putExtra(EXTRA_ROOM_DESCRIPTION, getIntent().getStringExtra(EXTRA_ROOM_DESCRIPTION));

        intent.putExtra(BookingReviewActivity.EXTRA_TOTAL_PRICE, parsePrice(tvTotalPrice.getText().toString()));
        intent.putExtra(BookingReviewActivity.EXTRA_ROOM_PRICE, baseRoomPrice);
        intent.putExtra(BookingReviewActivity.EXTRA_TAX_FEE, parsePrice(tvTaxFee.getText().toString()));
        intent.putExtra(BookingReviewActivity.EXTRA_REFUND_FEE, currentRefundFee);
        intent.putExtra(BookingReviewActivity.EXTRA_INSURANCE_FEE, currentInsuranceFee);

        // Guest Name
        String guestName = (tvContactName != null) ? tvContactName.getText().toString() : "Khách";
        intent.putExtra(BookingReviewActivity.EXTRA_GUEST_NAME, guestName);

        // Special Requests
        StringBuilder requests = new StringBuilder();
        if (specialRequests != null) {
            for (String req : specialRequests)
                requests.append(req).append("\n");
        }
        if (otherRequest != null && !otherRequest.isEmpty())
            requests.append(otherRequest);
        intent.putExtra(BookingReviewActivity.EXTRA_SPECIAL_REQUEST, requests.toString());

        // Pass Time
        intent.putExtra(BookingReviewActivity.EXTRA_CHECK_IN_TIME,
                specialCheckInTime != null ? specialCheckInTime : "14:00");
        intent.putExtra(BookingReviewActivity.EXTRA_CHECK_OUT_TIME,
                specialCheckOutTime != null ? specialCheckOutTime : "12:00");

        // Pass Partner ID and Room Type ID for booking creation
        try {
            if (hotelId != null) {
                intent.putExtra("PARTNER_ID", Integer.parseInt(hotelId));
            }
            if (roomTypeId != null) {
                intent.putExtra("ROOM_TYPE_ID", Integer.parseInt(roomTypeId));
            }
        } catch (NumberFormatException e) {
            // Use 0 as default
        }
        intent.putExtra("ROOM_QUANTITY", getIntent().getIntExtra("ROOM_QUANTITY", 1));
        intent.putExtra("GUEST_NAME", contactName);
        intent.putExtra("GUEST_PHONE", contactPhone);
        intent.putExtra("GUEST_EMAIL", contactEmail);
        intent.putStringArrayListExtra("SPECIAL_REQUESTS", specialRequests);
        intent.putExtra("SPECIAL_REQUESTS_JSON", specialRequestsJson);
        startActivity(intent);
    }

    private long parsePrice(String priceStr) {
        try {
            String clean = priceStr.replaceAll("[^0-9]", "");
            return Long.parseLong(clean);
        } catch (Exception e) {
            return 0;
        }
    }

    private void bindData() {
        // Set hotel name in header and card
        if (hotelName != null && !hotelName.isEmpty()) {
            tvHeaderHotelName.setText(hotelName);
            tvCardHotelName.setText(hotelName);
        }

        // Capacity Logic
        int baseCapacity = getIntent().getIntExtra(EXTRA_BASE_CAPACITY, 2);
        int maxCapacity = getIntent().getIntExtra(EXTRA_MAX_CAPACITY, 4);
        int guestCount = getIntent().getIntExtra(EXTRA_GUEST_COUNT, 2);
        String roomDescription = getIntent().getStringExtra(EXTRA_ROOM_DESCRIPTION);

        int displayCapacity = (guestCount > baseCapacity) ? maxCapacity : baseCapacity;
        if (tvGuestCapacity != null) {
            tvGuestCapacity.setText(displayCapacity + " Người lớn / phòng");
        }

        if (tvBedInfo != null) {
            if (roomDescription != null && !roomDescription.isEmpty()) {
                tvBedInfo.setText(roomDescription);
            } else {
                tvBedInfo.setText("1 giường đôi");
            }
        }

        // Set room type name
        if (roomName != null && !roomName.isEmpty()) {
            tvRoomTypeName.setText("(1x) " + roomName);
            // Also set in price detail section
            if (tvRoomPriceDetail != null) {
                tvRoomPriceDetail.setText("(1x) " + roomName);
            }
        }

        // Set room price
        parseBaseRoomPrice();
        bindPriceData();

        // Set user info
        bindUserData();

        // Set check-in/check-out dates
        updateHeaderDates();
    }

    private void updateHeaderDates() {
        String inTime = (specialCheckInTime != null && !specialCheckInTime.isEmpty()) ? specialCheckInTime : "14:00";
        String outTime = (specialCheckOutTime != null && !specialCheckOutTime.isEmpty()) ? specialCheckOutTime
                : "12:00";

        if (checkInDate != null && !checkInDate.isEmpty()) {
            tvCheckInDate.setText(checkInDate + " (" + inTime + ")");
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, dd MMM yyyy (" + inTime + ")",
                    new Locale("vi", "VN"));
            Calendar checkIn = Calendar.getInstance();
            tvCheckInDate.setText(dateFormat.format(checkIn.getTime()));
        }

        if (checkOutDate != null && !checkOutDate.isEmpty()) {
            tvCheckOutDate.setText(checkOutDate + " (" + outTime + ")");
        } else {
            SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, dd MMM yyyy (" + outTime + ")",
                    new Locale("vi", "VN"));
            Calendar checkOut = Calendar.getInstance();
            checkOut.add(Calendar.DAY_OF_MONTH, 1);
            tvCheckOutDate.setText(dateFormat.format(checkOut.getTime()));
        }
    }

    private void bindPriceData() {
        NumberFormat formatter = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));

        // Parse room price
        BigDecimal price = BigDecimal.ZERO;
        if (roomPrice != null && !roomPrice.isEmpty()) {
            try {
                price = new BigDecimal(roomPrice);
            } catch (NumberFormatException e) {
                price = BigDecimal.ZERO;
            }
        }

        String formattedPrice = formatter.format(price) + " VND";

        // Set price to room price TextView (this is just the room price per night/total
        // base)
        if (tvRoomPrice != null) {
            tvRoomPrice.setText(formattedPrice);
        }

        // Calculate total price with tax/fees from server
        calculatePriceFromServer();
    }

    private void bindUserData() {
        TokenManager tokenManager = TokenManager.getInstance();
        int userId = tokenManager.getUserId();

        if (userId <= 0) {
            // No valid user ID, show fallback
            showGuestUser();
            return;
        }

        // Call API to get user profile
        ApiService apiService = ApiClient.getInstance().getApiService();
        apiService.getUserById((long) userId)
                .enqueue(new Callback<com.hotello.androidclient.model.user.UserResponse>() {
                    @Override
                    public void onResponse(Call<com.hotello.androidclient.model.user.UserResponse> call,
                            Response<com.hotello.androidclient.model.user.UserResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            com.hotello.androidclient.model.user.UserResponse user = response.body();
                            displayUserInfo(user.getName(), user.getEmail(), user.getPhoneNumber());

                            // Update TokenManager with fresh data
                            Integer userIdFromResponse = user.getId() != null ? user.getId().intValue() : null;
                            tokenManager.saveUserInfo(userIdFromResponse, user.getName(), user.getEmail(),
                                    user.getPhoneNumber());
                        } else {
                            // API failed, try cached data
                            displayUserInfo(tokenManager.getUserName(), tokenManager.getUserEmail(),
                                    tokenManager.getUserPhone());
                        }
                    }

                    @Override
                    public void onFailure(Call<com.hotello.androidclient.model.user.UserResponse> call, Throwable t) {
                        // Network error, use cached data
                        displayUserInfo(tokenManager.getUserName(), tokenManager.getUserEmail(),
                                tokenManager.getUserPhone());
                    }
                });
    }

    private void showGuestUser() {
        if (tvUserName != null) {
            tvUserName.setText("Khách");
        }
        if (tvContactName != null) {
            tvContactName.setText("Khách");
        }
    }

    private void displayUserInfo(String name, String email, String phone) {
        if (tvUserName != null) {
            if (name != null && !name.isEmpty()) {
                tvUserName.setText(name);
            } else {
                tvUserName.setText("Khách");
            }
        }

        if (tvUserEmail != null) {
            if (email != null && !email.isEmpty()) {
                tvUserEmail.setText(email);
            } else {
                tvUserEmail.setText("");
            }
        }

        // Bind contact info section
        if (tvContactName != null) {
            if (name != null && !name.isEmpty()) {
                String displayName = capitalizeWords(name);
                tvContactName.setText(displayName);
            } else {
                tvContactName.setText("Khách");
            }
        }

        if (tvContactInfo != null) {
            StringBuilder contactInfo = new StringBuilder();
            if (email != null && !email.isEmpty()) {
                contactInfo.append(email);
            }
            if (phone != null && !phone.isEmpty()) {
                if (contactInfo.length() > 0) {
                    contactInfo.append(" • ");
                }
                contactInfo.append(phone);
            }
            tvContactInfo.setText(contactInfo.toString());
        }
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

    private void setupListeners() {
        // Back button
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Contact info card click to edit
        if (cardContactInfo != null) {
            cardContactInfo.setOnClickListener(v -> openCustomerInfoActivity());
        }

        // Special request card click to edit
        if (cardSpecialRequest != null) {
            cardSpecialRequest.setOnClickListener(v -> openSpecialRequestActivity());
        }

        // Extra services checkboxes
        CompoundButton.OnCheckedChangeListener extraServiceListener = (buttonView, isChecked) -> {
            updateExtraServicesTotal();
            updatePriceDisplay();
        };

        if (cbInsurance != null) {
            cbInsurance.setOnCheckedChangeListener(extraServiceListener);
        }
        if (cbRefund != null) {
            cbRefund.setOnCheckedChangeListener(extraServiceListener);
        }
    }

    private void openCustomerInfoActivity() {
        Intent intent = new Intent(this, CustomerInfoActivity.class);

        // Pass current contact info
        if (contactName != null) {
            intent.putExtra(CustomerInfoActivity.EXTRA_CONTACT_NAME, contactName);
        }
        if (contactEmail != null) {
            intent.putExtra(CustomerInfoActivity.EXTRA_CONTACT_EMAIL, contactEmail);
        }
        if (contactPhone != null) {
            intent.putExtra(CustomerInfoActivity.EXTRA_CONTACT_PHONE, contactPhone);
        }

        customerInfoLauncher.launch(intent);
    }

    private void updateContactInfoUI() {
        if (tvContactName != null && contactName != null) {
            tvContactName.setText(contactName);
        }

        if (tvContactInfo != null) {
            StringBuilder info = new StringBuilder();
            if (contactEmail != null && !contactEmail.isEmpty()) {
                info.append(contactEmail);
            }
            if (contactPhone != null && !contactPhone.isEmpty()) {
                if (info.length() > 0) {
                    info.append(" • ");
                }
                info.append("+84").append(contactPhone);
            }
            tvContactInfo.setText(info.toString());
        }
    }

    private void openSpecialRequestActivity() {
        Intent intent = new Intent(this, SpecialRequestActivity.class);
        intent.putStringArrayListExtra(SpecialRequestActivity.EXTRA_SPECIAL_REQUESTS, specialRequests);
        intent.putExtra(SpecialRequestActivity.EXTRA_CHECK_IN_TIME, specialCheckInTime);
        intent.putExtra(SpecialRequestActivity.EXTRA_CHECK_OUT_TIME, specialCheckOutTime);
        intent.putExtra(SpecialRequestActivity.EXTRA_OTHER_REQUEST, otherRequest);
        specialRequestLauncher.launch(intent);
    }

    private void updateSpecialRequestUI() {
        if (specialRequests == null || specialRequests.isEmpty()) {
            if (tvSpecialRequestDetail != null) {
                tvSpecialRequestDetail.setText("Thêm yêu cầu đặc biệt");
            }
            if (tvSpecialRequestDisclaimer != null) {
                tvSpecialRequestDisclaimer.setVisibility(View.GONE);
            }
        } else {
            String displayText = SpecialRequestActivity.buildDisplayText(
                    specialRequests, specialCheckInTime, specialCheckOutTime);
            if (tvSpecialRequestDetail != null) {
                tvSpecialRequestDetail.setText(displayText);
            }
            if (tvSpecialRequestDisclaimer != null) {
                tvSpecialRequestDisclaimer.setVisibility(View.VISIBLE);
            }
        }
    }

    private void confirmBooking() {
        // TODO: Implement booking logic
        // Call API to create booking
        Toast.makeText(this, "Đặt phòng thành công!", Toast.LENGTH_SHORT).show();

        // Navigate back to home or show booking confirmation
        finish();
    }

    private void updateExtraServicesTotal() {
        // Trigger price calculation from server
        calculatePriceFromServer();
    }

    private void updatePriceDisplay() {
        // This method is now handled by calculatePriceFromServer callback
        // But we keep empty logic or simple fallback if needed to avoid compilation
        // errors
    }

    private void calculatePriceFromServer() {
        ApiService apiService = ApiClient.getInstance().getApiService();

        Integer parsedRoomTypeId = null;
        try {
            parsedRoomTypeId = Integer.parseInt(roomTypeId);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid Room Type ID", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean hasInsurance = cbInsurance != null && cbInsurance.isChecked();
        boolean hasRefund = cbRefund != null && cbRefund.isChecked();

        PriceCalculationRequest request = new PriceCalculationRequest(
                parsedRoomTypeId,
                hasInsurance,
                hasRefund);
        request.setNights(nights);
        // Optional context info
        request.setRoomName(roomName);
        if (tvCheckInDate != null)
            request.setCheckInDate(tvCheckInDate.getText().toString());
        if (tvCheckOutDate != null)
            request.setCheckOutDate(tvCheckOutDate.getText().toString());

        // Show loading header or progress if needed
        if (tvTotalPriceHeader != null) {
            tvTotalPriceHeader.setText("Đang tính...");
        }

        apiService.calculatePrice(request).enqueue(new Callback<ApiResponse<PriceCalculationResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<PriceCalculationResponse>> call,
                    Response<ApiResponse<PriceCalculationResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    PriceCalculationResponse priceData = response.body().getData();
                    updatePriceUI(priceData);
                } else {
                    Toast.makeText(OrderActivity.this, "Lỗi tính giá: " + response.message(), Toast.LENGTH_SHORT)
                            .show();
                    // Fallback to basic calculation
                    long extra = (hasInsurance ? INSURANCE_PRICE : 0) + (hasRefund ? REFUND_PRICE : 0);
                    updateFallbackPriceUI(baseRoomPrice + extra);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PriceCalculationResponse>> call, Throwable t) {
                Toast.makeText(OrderActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                // Fallback
                long extra = (hasInsurance ? INSURANCE_PRICE : 0) + (hasRefund ? REFUND_PRICE : 0);
                updateFallbackPriceUI(baseRoomPrice + extra);
            }
        });
    }

    private void updatePriceUI(PriceCalculationResponse priceData) {
        NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        String formattedTotal = currencyFormat.format(priceData.getTotalPrice()) + " VND";

        if (tvTotalPrice != null) {
            tvTotalPrice.setText(formattedTotal);
        }
        if (tvTotalPriceHeader != null) {
            tvTotalPriceHeader.setText(formattedTotal);
        }

        // Update Tax & Fees
        if (tvTaxFee != null) {
            tvTaxFee.setText(currencyFormat.format(priceData.getTaxAndFees()) + " VND");
        }

        // Update Refund Fee
        if (llRefundFeeRow != null && tvRefundFee != null) {
            Long refundPrice = priceData.getRefundPrice();
            if (refundPrice != null && refundPrice > 0) {
                llRefundFeeRow.setVisibility(View.VISIBLE);
                tvRefundFee.setText(currencyFormat.format(refundPrice) + " VND");
                currentRefundFee = refundPrice;
            } else {
                llRefundFeeRow.setVisibility(View.GONE);
                currentRefundFee = 0;
            }
        }

        // Update Insurance Fee
        if (llInsuranceFeeRow != null && tvInsuranceFee != null) {
            Long insurancePrice = priceData.getInsurancePrice();
            if (insurancePrice != null && insurancePrice > 0) {
                llInsuranceFeeRow.setVisibility(View.VISIBLE);
                tvInsuranceFee.setText(currencyFormat.format(insurancePrice) + " VND");
                currentInsuranceFee = insurancePrice;
            } else {
                llInsuranceFeeRow.setVisibility(View.GONE);
                currentInsuranceFee = 0;
            }
        }

        // Update Room Price (Base) to match server
        if (tvRoomPrice != null && priceData.getBasePrice() != null) {
            tvRoomPrice.setText(currencyFormat.format(priceData.getBasePrice()) + " VND");
        }
    }

    private void updateFallbackPriceUI(long totalPrice) {
        NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        String formattedTotal = currencyFormat.format(totalPrice) + " VND";

        if (tvTotalPrice != null) {
            tvTotalPrice.setText(formattedTotal);
        }
        if (tvTotalPriceHeader != null) {
            tvTotalPriceHeader.setText(formattedTotal);
        }
    }

    private void parseBaseRoomPrice() {
        try {
            if (roomPrice != null && !roomPrice.isEmpty()) {
                // Handle scientific notation or simple string
                BigDecimal bd = new BigDecimal(roomPrice);
                baseRoomPrice = bd.longValue();
            }
        } catch (Exception e) {
            // Try parsing as double if BigDecimal fails (though BigDecimal is robust)
            // Or remove separators if it's formatted text
            try {
                String cleanPrice = roomPrice.replace(",", "");
                baseRoomPrice = (long) Double.parseDouble(cleanPrice);
            } catch (Exception ex) {
                baseRoomPrice = 0;
            }
        }
    }
}
