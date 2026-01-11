package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.R;

import java.text.NumberFormat;
import java.util.Locale;

public class BookingReviewActivity extends BaseActivity {

    // Intent Extras Constants
    public static final String EXTRA_HOTEL_NAME = "HOTEL_NAME";
    public static final String EXTRA_ROOM_NAME = "ROOM_NAME";
    public static final String EXTRA_CHECK_IN_DATE = "CHECK_IN_DATE";
    public static final String EXTRA_CHECK_OUT_DATE = "CHECK_OUT_DATE";
    public static final String EXTRA_GUEST_NAME = "GUEST_NAME";
    public static final String EXTRA_SPECIAL_REQUEST = "SPECIAL_REQUEST";
    public static final String EXTRA_TOTAL_PRICE = "TOTAL_PRICE";
    public static final String EXTRA_ROOM_PRICE = "ROOM_PRICE";
    public static final String EXTRA_TAX_FEE = "TAX_FEE";
    public static final String EXTRA_REFUND_FEE = "REFUND_FEE";
    public static final String EXTRA_INSURANCE_FEE = "INSURANCE_FEE";
    public static final String EXTRA_BASE_CAPACITY = "BASE_CAPACITY";
    public static final String EXTRA_MAX_CAPACITY = "MAX_CAPACITY";
    public static final String EXTRA_ROOM_DESCRIPTION = "ROOM_DESCRIPTION";
    public static final String EXTRA_GUEST_COUNT = "GUEST_COUNT";
    public static final String EXTRA_CHECK_IN_TIME = "CHECK_IN_TIME";
    public static final String EXTRA_CHECK_OUT_TIME = "CHECK_OUT_TIME";

    private TextView tvHotelName, tvCheckInDate, tvCheckOutDate, tvCheckInTime, tvCheckOutTime, tvRoomType,
            tvNightCount;
    private TextView tvGuestName, tvSpecialRequest;
    private TextView tvRoomPriceDesc, tvTotalBasePrice, tvFinalPrice, tvTaxFee, tvTotalPriceHeader;
    private View llRefundFeeRow;
    private TextView tvRefundFee;
    private View llInsuranceFeeRow;
    private TextView tvInsuranceFee;
    private TextView tvTermsConditions;
    private TextView tvGuestCapacity, tvBedInfo;
    private ImageView btnBack;
    private Button btnContinuePayment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_review);

        initializeViews();
        setupListeners();
        bindData();
        highlightTerms();
    }

    private void initializeViews() {
        tvHotelName = findViewById(R.id.tv_hotel_name);
        tvCheckInDate = findViewById(R.id.tv_check_in_date);
        tvNightCount = findViewById(R.id.tv_night_count);
        tvCheckOutDate = findViewById(R.id.tv_check_out_date);
        tvCheckInTime = findViewById(R.id.tv_check_in_time);
        tvCheckOutTime = findViewById(R.id.tv_check_out_time);
        tvRoomType = findViewById(R.id.tv_room_type);
        tvGuestName = findViewById(R.id.tv_guest_name);
        tvSpecialRequest = findViewById(R.id.tv_special_request);
        tvRoomPriceDesc = findViewById(R.id.tv_room_price_desc);
        tvTotalBasePrice = findViewById(R.id.tv_total_base_price);
        tvTaxFee = findViewById(R.id.tv_tax_fee);
        llRefundFeeRow = findViewById(R.id.ll_refund_fee_row);
        tvRefundFee = findViewById(R.id.tv_refund_fee);
        llInsuranceFeeRow = findViewById(R.id.ll_insurance_fee_row);
        tvInsuranceFee = findViewById(R.id.tv_insurance_fee);
        tvFinalPrice = findViewById(R.id.tv_final_price);
        tvTotalPriceHeader = findViewById(R.id.tv_total_price_header);
        tvTermsConditions = findViewById(R.id.tv_terms_conditions);
        tvGuestCapacity = findViewById(R.id.tv_guest_capacity);
        tvBedInfo = findViewById(R.id.tv_bed_info);

        btnBack = findViewById(R.id.btn_back);
        btnContinuePayment = findViewById(R.id.btn_continue_payment);
    }

    private void setupListeners() {
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        if (btnContinuePayment != null) {
            btnContinuePayment.setOnClickListener(v -> {
                Intent paymentIntent = new Intent(BookingReviewActivity.this, PaymentMethodActivity.class);

                // Pass existing extras
                Intent sourceIntent = getIntent();
                if (sourceIntent != null) {
                    paymentIntent.putExtra("HOTEL_NAME", sourceIntent.getStringExtra(EXTRA_HOTEL_NAME));
                    paymentIntent.putExtra("HOTEL_IMAGE_URL", sourceIntent.getStringExtra("HOTEL_IMAGE_URL"));
                    paymentIntent.putExtra("CHECK_IN_DATE", sourceIntent.getStringExtra(EXTRA_CHECK_IN_DATE));
                    paymentIntent.putExtra("CHECK_OUT_DATE", sourceIntent.getStringExtra(EXTRA_CHECK_OUT_DATE));
                    paymentIntent.putExtra("CHECK_IN_TIME", sourceIntent.getStringExtra(EXTRA_CHECK_IN_TIME));
                    paymentIntent.putExtra("CHECK_OUT_TIME", sourceIntent.getStringExtra(EXTRA_CHECK_OUT_TIME));

                    paymentIntent.putExtra("ROOM_PRICE", sourceIntent.getLongExtra(EXTRA_ROOM_PRICE, 0));
                    paymentIntent.putExtra("TAX_FEE", sourceIntent.getLongExtra(EXTRA_TAX_FEE, 0));
                    paymentIntent.putExtra("REFUND_FEE", sourceIntent.getLongExtra(EXTRA_REFUND_FEE, 0));
                    paymentIntent.putExtra("INSURANCE_FEE", sourceIntent.getLongExtra(EXTRA_INSURANCE_FEE, 0));

                    long totalPrice = sourceIntent.getLongExtra(EXTRA_TOTAL_PRICE, 0);
                    NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
                    paymentIntent.putExtra("TOTAL_PRICE", currencyFormat.format(totalPrice));

                    // Pass additional booking data
                    paymentIntent.putExtra("PARTNER_ID", sourceIntent.getIntExtra("PARTNER_ID", 0));
                    paymentIntent.putExtra("ROOM_TYPE_ID", sourceIntent.getIntExtra("ROOM_TYPE_ID", 0));
                    paymentIntent.putExtra("ROOM_TYPE_NAME", sourceIntent.getStringExtra(EXTRA_ROOM_NAME));
                    paymentIntent.putExtra("ROOM_QUANTITY", sourceIntent.getIntExtra("ROOM_QUANTITY", 1));
                    paymentIntent.putExtra("GUEST_NAME", sourceIntent.getStringExtra(EXTRA_GUEST_NAME));
                    paymentIntent.putExtra("GUEST_PHONE", sourceIntent.getStringExtra("GUEST_PHONE"));
                    paymentIntent.putExtra("GUEST_EMAIL", sourceIntent.getStringExtra("GUEST_EMAIL"));
                    paymentIntent.putExtra("SPECIAL_REQUESTS",
                            sourceIntent.getStringArrayListExtra(EXTRA_SPECIAL_REQUEST));
                    paymentIntent.putExtra("SPECIAL_REQUESTS_JSON",
                            sourceIntent.getStringExtra("SPECIAL_REQUESTS_JSON"));
                }

                startActivity(paymentIntent);
            });
        }
    }

    private void bindData() {
        Intent intent = getIntent();
        if (intent != null) {
            String hotelName = intent.getStringExtra(EXTRA_HOTEL_NAME);
            String roomName = intent.getStringExtra(EXTRA_ROOM_NAME);
            String checkIn = intent.getStringExtra(EXTRA_CHECK_IN_DATE);
            String checkOut = intent.getStringExtra(EXTRA_CHECK_OUT_DATE);
            String guestName = intent.getStringExtra(EXTRA_GUEST_NAME);
            java.util.ArrayList<String> specialRequestsList = intent.getStringArrayListExtra(EXTRA_SPECIAL_REQUEST);
            String specialRequest = "";
            if (specialRequestsList != null && !specialRequestsList.isEmpty()) {
                specialRequest = String.join("\n", specialRequestsList);
            }
            long totalPrice = intent.getLongExtra(EXTRA_TOTAL_PRICE, 0);
            long roomPrice = intent.getLongExtra(EXTRA_ROOM_PRICE, 0);
            long taxFee = intent.getLongExtra(EXTRA_TAX_FEE, 0);
            long refundFee = intent.getLongExtra(EXTRA_REFUND_FEE, 0);
            long insuranceFee = intent.getLongExtra(EXTRA_INSURANCE_FEE, 0);

            // Capacity Logic
            int baseCapacity = intent.getIntExtra(EXTRA_BASE_CAPACITY, 2);
            int maxCapacity = intent.getIntExtra(EXTRA_MAX_CAPACITY, 4);
            int guestCount = intent.getIntExtra(EXTRA_GUEST_COUNT, 2);
            String checkInTime = intent.getStringExtra(EXTRA_CHECK_IN_TIME);
            String checkOutTime = intent.getStringExtra(EXTRA_CHECK_OUT_TIME);
            String roomDescription = intent.getStringExtra(EXTRA_ROOM_DESCRIPTION);

            int displayCapacity = (guestCount > baseCapacity) ? maxCapacity : baseCapacity;
            if (tvGuestCapacity != null)
                tvGuestCapacity.setText(displayCapacity + " khách/phòng");

            if (tvBedInfo != null) {
                if (roomDescription != null && !roomDescription.isEmpty()) {
                    tvBedInfo.setText(roomDescription);
                } else {
                    tvBedInfo.setText("1 giường đôi");
                }
            }

            if (hotelName != null)
                tvHotelName.setText(hotelName);
            if (roomName != null) {
                tvRoomType.setText("(1x) " + roomName);
                tvRoomPriceDesc.setText("(1x) " + hotelName + ", " + roomName);
            }
            if (checkIn != null)
                tvCheckInDate.setText(formatShortDate(checkIn));
            if (checkOut != null)
                tvCheckOutDate.setText(formatShortDate(checkOut));
            if (guestName != null)
                tvGuestName.setText(guestName);

            if (tvCheckInTime != null && checkInTime != null)
                tvCheckInTime.setText(checkInTime);
            if (tvCheckOutTime != null && checkOutTime != null)
                tvCheckOutTime.setText(checkOutTime);

            if (specialRequest != null && !specialRequest.isEmpty()) {
                tvSpecialRequest.setText(specialRequest);
            } else {
                tvSpecialRequest.setText("-");
            }

            NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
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
            tvTotalPriceHeader.setText(currencyFormat.format(totalPrice) + " VND");

            if (tvNightCount != null) {
                int nights = calculateNights(checkIn, checkOut);
                tvNightCount.setText(nights + " đêm");
            }
        }
    }

    private String formatShortDate(String dateStr) {
        if (dateStr == null)
            return "";
        // Removes year (e.g., " 2026") and time part (e.g., " (14:00)")
        return dateStr.replaceAll("\\s\\d{4}", "").replaceAll("\\s\\(.*\\)", "");
    }

    private int calculateNights(String checkIn, String checkOut) {
        if (checkIn == null || checkOut == null)
            return 1;
        try {
            // Check strings like "Th 4, 08 thg 1 2026 (14:00)" or "08 thg 1 2026 (14:00)"
            // Clean up: remove Day of week prefix ("Th 2, ", "CN, " etc) and time suffix ("
            // (14:00)")
            String cleanCheckIn = checkIn.replaceAll("^(Th\\s\\d|CN),\\s*", "").replaceAll("\\s*\\(.*\\)$", "").trim();
            String cleanCheckOut = checkOut.replaceAll("^(Th\\s\\d|CN),\\s*", "").replaceAll("\\s*\\(.*\\)$", "")
                    .trim();

            // Format: "dd thg MM yyyy"
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd thg MM yyyy", new Locale("vi", "VN"));
            java.util.Date date1 = sdf.parse(cleanCheckIn);
            java.util.Date date2 = sdf.parse(cleanCheckOut);

            if (date1 != null && date2 != null) {
                long diff = date2.getTime() - date1.getTime();
                int nights = (int) java.util.concurrent.TimeUnit.DAYS.convert(diff,
                        java.util.concurrent.TimeUnit.MILLISECONDS);
                return Math.max(nights, 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 1;
    }

    private void highlightTerms() {
        if (tvTermsConditions == null)
            return;

        String text = tvTermsConditions.getText().toString();
        SpannableString spannable = new SpannableString(text);

        // Highlight "Điều khoản và Điều kiện"
        String target = "Điều khoản và Điều kiện";
        int start = text.indexOf(target);
        if (start >= 0) {
            spannable.setSpan(new ForegroundColorSpan(Color.parseColor("#2196F3")), start, start + target.length(), 0);
        }

        tvTermsConditions.setText(spannable);
    }
}
