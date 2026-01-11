package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.roomtype.RoomTypeResponse;
import com.hotello.androidclient.dto.response.ResponseData;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;
import com.hotello.androidclient.utils.ImageLoader;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoomDetailActivity extends AppCompatActivity {

    private static final String TAG = "RoomDetailActivity";

    private String roomTypeIdStr;
    private Integer roomTypeId;
    private String roomName;
    private String hotelId;

    // Views
    private ImageButton btnBack;
    private Button btnReserve;
    private ImageView roomImage;
    private TextView tvRoomName;
    private TextView tvPriceBottom;
    private TextView tvOriginalPrice;
    private TextView tvDiscountedPrice;
    private TextView tvRoomDescription;

    // Info Cards (Bed, Guest, Size)
    private TextView tvBedInfo;
    private TextView tvGuestCapacity;
    private TextView tvRoomSize;

    private RoomTypeResponse currentRoomType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_detail);

        // Get data from intent
        Intent intent = getIntent();
        if (intent != null) {
            roomTypeIdStr = intent.getStringExtra("ROOM_ID");
            roomName = intent.getStringExtra("ROOM_NAME");
            hotelId = intent.getStringExtra("HOTEL_ID");

            try {
                if (roomTypeIdStr != null) {
                    roomTypeId = Integer.parseInt(roomTypeIdStr);
                }
            } catch (NumberFormatException e) {
                Log.e(TAG, "Invalid Room Type ID: " + roomTypeIdStr);
            }
        }

        initializeViews();
        setupListeners();

        if (roomTypeId != null) {
            loadRoomDetails(roomTypeId);
        } else {
            Toast.makeText(this, "Lỗi: Không tìm thấy thông tin phòng", Toast.LENGTH_SHORT).show();
            // Optional: finish(); based on UX
        }
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        btnReserve = findViewById(R.id.btnReserve);
        roomImage = findViewById(R.id.roomImage);
        tvRoomName = findViewById(R.id.tvRoomName);
        tvPriceBottom = findViewById(R.id.tvPriceBottom);
        tvOriginalPrice = findViewById(R.id.tvOriginalPrice);
        tvDiscountedPrice = findViewById(R.id.tvDiscountedPrice);

        // Find TextView inside layout structure
        // Since I don't have IDs for all description textviews in the XML provided in
        // step 314,
        // I'll try to find them by strict hierarchy or assume user might need to add
        // IDs.
        // Looking at XML:
        // Description seems to be:
        // <TextView android:text="Tổng quan" ... />
        // <TextView android:text="Hãy thư giãn..." ... /> -> This one likely doesn't
        // have ID.
        // I should stick to binding what has IDs or update XML.
        // XML provided has NO ID for description TextView.
        // I will assume for now I can't bind description unless I update XML or find it
        // by other means.
        // Actually, Step 314 XML shows NO ID for description content.

        // However, I can bind Bed/Guest/Size details if I traverse, but easier to just
        // bind main fields first.
        // The XML in 314 shows:
        // Bed info: TextView with "1 Bedroom" text. No ID.
        // Guest info: TextView with "2 Guest" text. No ID.
        // Size info: TextView with "30 sqm" text. No ID.

        // I will populate the Title, Price, Image first as they are critical.
        // And I'll request USER to add IDs if needed or update XML myself.
        // I'll proceed with binding IDs that EXIST.
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnReserve.setOnClickListener(v -> navigateToOrder());
    }

    private void loadRoomDetails(Integer id) {
        ApiClient.getInstance().getApiService().getRoomTypeById(id)
                .enqueue(new Callback<ResponseData<RoomTypeResponse>>() {
                    @Override
                    public void onResponse(Call<ResponseData<RoomTypeResponse>> call,
                            Response<ResponseData<RoomTypeResponse>> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                            currentRoomType = response.body().getData();
                            bindData(currentRoomType);
                        } else {
                            Log.e(TAG, "Failed to load room details: " + response.code());
                            Toast.makeText(RoomDetailActivity.this, "Không thể tải thông tin phòng", Toast.LENGTH_SHORT)
                                    .show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseData<RoomTypeResponse>> call, Throwable t) {
                        Log.e(TAG, "API call failed", t);
                        Toast.makeText(RoomDetailActivity.this, "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void bindData(RoomTypeResponse roomType) {
        if (roomType == null)
            return;

        // Name
        tvRoomName.setText(roomType.getTypeName());

        // Price formatting
        NumberFormat formatter = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
        if (roomType.getPrice() != null) {
            String priceStr = formatter.format(roomType.getPrice()) + " VND";
            tvPriceBottom.setText(priceStr);
            tvDiscountedPrice.setText(priceStr + " /phòng/đêm");
        }

        if (roomType.getBasePrice() != null) {
            tvOriginalPrice.setText(formatter.format(roomType.getBasePrice()) + " VND");
            tvOriginalPrice
                    .setPaintFlags(tvOriginalPrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            tvOriginalPrice.setVisibility(View.GONE);
        }

        // Image
        if (roomType.getImageUrl() != null && !roomType.getImageUrl().isEmpty()) {
            ImageLoader.loadImageFromUrl(this, roomImage, roomType.getImageUrl());
        }

        // Button state
        if (!roomType.isAvailable()) {
            btnReserve.setEnabled(false);
            btnReserve.setText("Hết phòng");
            btnReserve.setBackgroundColor(getResources().getColor(android.R.color.darker_gray, null));
        } else {
            btnReserve.setEnabled(true);
            btnReserve.setText("Đặt");
        }
    }

    private void navigateToOrder() {
        if (currentRoomType == null)
            return;

        Intent intent = new Intent(RoomDetailActivity.this, OrderActivity.class);
        intent.putExtra("ROOM_TYPE_ID", String.valueOf(currentRoomType.getId()));
        intent.putExtra("ROOM_NAME", currentRoomType.getTypeName());
        intent.putExtra("HOTEL_ID", hotelId);
        // Note: We might need HOTEL_NAME but we don't have it in RoomTypeResponse
        // directly unless we fetch it or passed it.
        // We can pass it from RoomListActivity!

        intent.putExtra("ROOM_PRICE", currentRoomType.getPrice() != null ? currentRoomType.getPrice().toString() : "0");
        intent.putExtra("ROOM_BASE_PRICE",
                currentRoomType.getBasePrice() != null ? currentRoomType.getBasePrice().toString() : "0");

        intent.putExtra(OrderActivity.EXTRA_BASE_CAPACITY,
                currentRoomType.getBaseCapacity() != null ? currentRoomType.getBaseCapacity() : 2);
        intent.putExtra(OrderActivity.EXTRA_MAX_CAPACITY,
                currentRoomType.getMaxCapacity() != null ? currentRoomType.getMaxCapacity() : 4);
        intent.putExtra(OrderActivity.EXTRA_ROOM_DESCRIPTION, currentRoomType.getDescription());

        // Pass dates if available from previous intent
        if (getIntent().hasExtra("CHECK_IN_DATE")) {
            intent.putExtra("CHECK_IN_DATE", getIntent().getStringExtra("CHECK_IN_DATE"));
            intent.putExtra("CHECK_OUT_DATE", getIntent().getStringExtra("CHECK_OUT_DATE"));
            intent.putExtra("NIGHTS", getIntent().getIntExtra("NIGHTS", 1));
            intent.putExtra(OrderActivity.EXTRA_GUEST_COUNT,
                    getIntent().getIntExtra(OrderActivity.EXTRA_GUEST_COUNT, 2));
        }

        startActivity(intent);
    }
}
