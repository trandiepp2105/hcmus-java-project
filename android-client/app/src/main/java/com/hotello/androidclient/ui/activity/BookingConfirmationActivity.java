package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.hotello.androidclient.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Activity to display booking confirmation after successful payment
 */
public class BookingConfirmationActivity extends BaseActivity {

    private ImageView btnBack;
    private ImageView ivHotelImage;
    private TextView tvBookingCode;

    private TextView tvHotelName;
    private TextView tvGuestName;
    private TextView tvRoomTypeName;
    private TextView tvCapacity;
    private TextView tvBedType;
    private TextView tvBreakfast;
    private TextView tvAmenities;
    private TextView tvSpecialRequests;
    private TextView tvCheckinTime;
    private TextView tvCheckinDate;
    private TextView tvCheckinTimeDisplay;
    private TextView tvCheckoutDate;
    private TextView tvCheckoutTimeDisplay;
    private TextView tvNightsCount;
    private Button btnContact;
    private TextView btnViewDetail;
    private ImageView ivExpandRoom;
    private LinearLayout layoutRoomDetails;

    private boolean isRoomExpanded = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_confirmation);

        initializeViews();
        setupListeners();
        displayData();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btn_back);
        ivHotelImage = findViewById(R.id.iv_hotel_image);
        tvBookingCode = findViewById(R.id.tv_booking_code);
        tvHotelName = findViewById(R.id.tv_hotel_name);
        tvGuestName = findViewById(R.id.tv_guest_name);
        tvRoomTypeName = findViewById(R.id.tv_room_type_name);
        tvCapacity = findViewById(R.id.tv_capacity);
        tvBedType = findViewById(R.id.tv_bed_type);
        tvBreakfast = findViewById(R.id.tv_breakfast);
        tvAmenities = findViewById(R.id.tv_amenities);
        tvSpecialRequests = findViewById(R.id.tv_special_requests);
        tvCheckinTime = findViewById(R.id.tv_checkin_time);
        tvCheckinDate = findViewById(R.id.tv_checkin_date);
        tvCheckinTimeDisplay = findViewById(R.id.tv_checkin_time_display);
        tvCheckoutDate = findViewById(R.id.tv_checkout_date);
        tvCheckoutTimeDisplay = findViewById(R.id.tv_checkout_time_display);
        tvNightsCount = findViewById(R.id.tv_nights_count);
        btnContact = findViewById(R.id.btn_contact);
        btnViewDetail = findViewById(R.id.btn_view_detail);
        ivExpandRoom = findViewById(R.id.iv_expand_room);
        layoutRoomDetails = findViewById(R.id.layout_room_details);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> {
            // Navigate to home/main activity
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        btnContact.setOnClickListener(v -> {
            // Handle contact button - could open phone dialer or chat
            // For now, just show a toast or navigate to a contact screen
        });

        if (btnViewDetail != null) {
            btnViewDetail.setOnClickListener(v -> {
                // Navigate to hotel details
                int partnerId = getIntent().getIntExtra("PARTNER_ID", 0);
                if (partnerId > 0) {
                    // Could navigate to hotel details
                }
            });
        }

        if (ivExpandRoom != null) {
            ivExpandRoom.setOnClickListener(v -> toggleRoomDetails());
        }

        // Also allow clicking on room type name to toggle
        if (tvRoomTypeName != null) {
            tvRoomTypeName.setOnClickListener(v -> toggleRoomDetails());
        }
    }

    private void toggleRoomDetails() {
        if (isRoomExpanded) {
            layoutRoomDetails.setVisibility(View.GONE);
            ivExpandRoom.animate().rotation(0).setDuration(200).start();
        } else {
            layoutRoomDetails.setVisibility(View.VISIBLE);
            ivExpandRoom.animate().rotation(180).setDuration(200).start();
        }
        isRoomExpanded = !isRoomExpanded;
    }

    private void displayData() {
        Intent intent = getIntent();

        // Booking code
        String bookingCode = intent.getStringExtra("BOOKING_CODE");
        if (bookingCode != null) {
            tvBookingCode.setText(bookingCode);
        }

        // Hotel name
        String hotelName = intent.getStringExtra("HOTEL_NAME");
        if (hotelName != null) {
            tvHotelName.setText(hotelName);
        }

        // Load hotel image from partner API
        int partnerId = intent.getIntExtra("PARTNER_ID", 0);
        if (partnerId > 0) {
            loadPartnerImage(partnerId);
        }

        // Guest name
        String guestName = intent.getStringExtra("GUEST_NAME");
        if (guestName != null) {
            tvGuestName.setText(guestName);
        }

        // Room type
        String roomTypeName = intent.getStringExtra("ROOM_TYPE_NAME");
        int roomQuantity = intent.getIntExtra("ROOM_QUANTITY", 1);
        if (roomTypeName != null) {
            tvRoomTypeName.setText("(" + roomQuantity + "x) " + roomTypeName);
        }

        // Check-in/out dates
        String checkInDate = intent.getStringExtra("CHECK_IN_DATE");
        String checkOutDate = intent.getStringExtra("CHECK_OUT_DATE");
        String checkInTime = intent.getStringExtra("CHECK_IN_TIME");
        String checkOutTime = intent.getStringExtra("CHECK_OUT_TIME");

        if (checkInDate != null) {
            tvCheckinDate.setText(formatDateForDisplay(checkInDate));
        }
        if (checkOutDate != null) {
            tvCheckoutDate.setText(formatDateForDisplay(checkOutDate));
        }
        if (checkInTime != null) {
            tvCheckinTimeDisplay.setText(checkInTime);
            tvCheckinTime.setText("Giờ nhận phòng (" + checkInTime + ")");
        }
        if (checkOutTime != null) {
            tvCheckoutTimeDisplay.setText(checkOutTime);
        }

        // Calculate nights
        int nights = calculateNights(checkInDate, checkOutDate);
        tvNightsCount.setText(nights + " đêm");

        // Special requests
        String specialRequests = intent.getStringExtra("SPECIAL_REQUESTS");
        if (specialRequests != null && !specialRequests.isEmpty()) {
            tvSpecialRequests.setText(specialRequests);
        } else {
            tvSpecialRequests.setText("Yêu cầu đặc biệt (tuỳ theo tình trạng sẵn có)");
        }

        // Default room details (could be passed from intent or fetched)
        tvCapacity.setText("4 khách/phòng");
        tvBedType.setText("2 giường cỡ queen");
        tvBreakfast.setText("Không bao gồm bữa sáng");
        tvAmenities.setText("WiFi miễn phí");
    }

    private void loadPartnerImage(int partnerId) {
        com.hotello.androidclient.network.ApiService apiService = com.hotello.androidclient.network.ApiClient
                .getInstance().getApiService();

        apiService.getPartnerById(partnerId)
                .enqueue(new retrofit2.Callback<com.hotello.androidclient.dto.partner.PartnerResponse>() {
                    @Override
                    public void onResponse(retrofit2.Call<com.hotello.androidclient.dto.partner.PartnerResponse> call,
                            retrofit2.Response<com.hotello.androidclient.dto.partner.PartnerResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            com.hotello.androidclient.dto.partner.PartnerResponse partner = response.body();
                            String primaryImageUrl = partner.getPrimaryImageUrl();

                            if (primaryImageUrl != null && !primaryImageUrl.isEmpty()) {
                                Glide.with(BookingConfirmationActivity.this)
                                        .load(primaryImageUrl)
                                        .placeholder(R.drawable.hotel_placeholder)
                                        .error(R.drawable.hotel_placeholder)
                                        .into(ivHotelImage);
                            } else {
                                // Fallback to placeholder if no primary image
                                ivHotelImage.setImageResource(R.drawable.hotel_placeholder);
                            }
                        }
                    }

                    @Override
                    public void onFailure(retrofit2.Call<com.hotello.androidclient.dto.partner.PartnerResponse> call,
                            Throwable t) {
                        // On error, show placeholder
                        ivHotelImage.setImageResource(R.drawable.hotel_placeholder);
                    }
                });
    }

    private String formatDateForDisplay(String date) {
        // Convert from "04 thg 1 2026" to "Th 5, 04 thg 1"
        // For simplicity, just return the input for now
        if (date == null)
            return "";

        // Remove year if present
        String shortDate = date.replaceAll("\\s\\d{4}$", "");
        return shortDate;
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
            SimpleDateFormat sdf = new SimpleDateFormat("dd thg MM yyyy", new Locale("vi", "VN"));
            Date date1 = sdf.parse(cleanCheckIn);
            Date date2 = sdf.parse(cleanCheckOut);

            if (date1 != null && date2 != null) {
                long diff = date2.getTime() - date1.getTime();
                int nights = (int) TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
                return Math.max(nights, 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 1;
    }

    @Override
    public void onBackPressed() {
        // Navigate to home instead of going back in stack
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
