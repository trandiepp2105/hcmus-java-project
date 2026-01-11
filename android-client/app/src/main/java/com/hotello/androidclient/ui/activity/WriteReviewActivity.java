package com.hotello.androidclient.ui.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.review.ReviewRequest;
import com.hotello.androidclient.dto.review.ReviewResponse;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;
import com.hotello.androidclient.utils.TokenManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WriteReviewActivity extends AppCompatActivity {

    private ImageView ivHotelImage;
    private TextView tvHotelName, tvRoomType, tvDateRange, tvOverallRatingText;
    private LinearLayout layoutOverallRating;
    private CheckBox cbFood, cbAnonymous;
    private EditText etComment;
    private Button btnSubmit;
    private LinearLayout layoutFoodRating;
    private LinearLayout viewFoodStars; // Container for food stars

    private int overallRating = 5;
    private int foodRating = 5;
    private boolean hasFood = false;

    // Categories
    private View layoutCatCleaning, layoutCatService, layoutCatAmenities, layoutCatLocation;
    private int ratingCleaning = 5, ratingService = 5, ratingAmenities = 5, ratingLocation = 5;

    private Integer bookingId;
    private Integer partnerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_write_review);

        // Get data from intent
        bookingId = getIntent().getIntExtra("BOOKING_ID", -1);
        partnerId = getIntent().getIntExtra("PARTNER_ID", -1);
        String hotelName = getIntent().getStringExtra("HOTEL_NAME");
        String roomType = getIntent().getStringExtra("ROOM_TYPE");
        String dates = getIntent().getStringExtra("DATES");
        String imageUrl = getIntent().getStringExtra("IMAGE_URL");

        if (bookingId == -1 || partnerId == -1) {
            Toast.makeText(this, "Thiếu thông tin booking", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();
        setupToolbar();
        bindData(hotelName, roomType, dates, imageUrl);
        setupInteractions();
    }

    private void initializeViews() {
        ivHotelImage = findViewById(R.id.iv_hotel_image);
        tvHotelName = findViewById(R.id.tv_hotel_name);
        tvRoomType = findViewById(R.id.tv_room_type);
        tvDateRange = findViewById(R.id.tv_date_range);
        tvOverallRatingText = findViewById(R.id.tv_overall_rating_text);
        layoutOverallRating = findViewById(R.id.layout_overall_rating);
        cbFood = findViewById(R.id.cb_food);
        cbAnonymous = findViewById(R.id.cb_anonymous);
        etComment = findViewById(R.id.et_comment);
        btnSubmit = findViewById(R.id.btn_submit);
        layoutFoodRating = findViewById(R.id.layout_food_rating);
        viewFoodStars = findViewById(R.id.view_food_stars);

        // Include layouts
        layoutCatCleaning = findViewById(R.id.layout_cat_cleaning);
        layoutCatService = findViewById(R.id.layout_cat_service);
        layoutCatAmenities = findViewById(R.id.layout_cat_amenities);
        layoutCatLocation = findViewById(R.id.layout_cat_location);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void bindData(String hotelName, String roomType, String dates, String imageUrl) {
        tvHotelName.setText(hotelName);
        tvRoomType.setText(roomType != null ? roomType : "Room");
        tvDateRange.setText(dates);
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this).load(imageUrl).into(ivHotelImage);
        }

        // Setup initial UI for categories
        setupCategoryUI(layoutCatCleaning, "Vệ sinh", R.drawable.ic_cleaning_services, 5);
        setupCategoryUI(layoutCatService, "Dịch vụ & Tiện ích", R.drawable.ic_room_service, 5);
        setupCategoryUI(layoutCatAmenities, "Tiện nghi phòng", R.drawable.ic_bedroom_parent, 5);
        setupCategoryUI(layoutCatLocation, "Vị trí", R.drawable.ic_location_on, 5);

        // Initial overall rating set to 5
        setStarRating(layoutOverallRating, 5);
        updateOverallText(5);

        // Setup food stars
        addStarsToLayout(viewFoodStars);
        setStarRating(viewFoodStars, 5);
    }

    private void setupInteractions() {
        // Overall Rating Click
        setupStarClick(layoutOverallRating, rating -> {
            overallRating = rating;
            updateOverallText(rating);
        });

        // Category Rating Clicks
        setupStarClick(layoutCatCleaning.findViewById(R.id.layout_stars), rating -> ratingCleaning = rating);
        setupStarClick(layoutCatService.findViewById(R.id.layout_stars), rating -> ratingService = rating);
        setupStarClick(layoutCatAmenities.findViewById(R.id.layout_stars), rating -> ratingAmenities = rating);
        setupStarClick(layoutCatLocation.findViewById(R.id.layout_stars), rating -> ratingLocation = rating);

        // Food Checkbox
        cbFood.setOnCheckedChangeListener((buttonView, isChecked) -> {
            hasFood = isChecked;
            layoutFoodRating.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        setupStarClick(viewFoodStars, rating -> foodRating = rating);

        // Submit Button
        btnSubmit.setOnClickListener(v -> submitReview());
    }

    // Helper to setup category row
    private void setupCategoryUI(View categoryLayout, String name, int iconRes, int initialRating) {
        TextView tvName = categoryLayout.findViewById(R.id.tv_category_name);
        ImageView ivIcon = categoryLayout.findViewById(R.id.iv_category_icon);
        LinearLayout layoutStars = categoryLayout.findViewById(R.id.layout_stars); // Pre-included stars in XML or added
                                                                                   // dynamically?
        // In XML item_review_category.xml, I already put 5 ImageViews with ids
        // iv_cat_star_1..5 inside layout_stars

        tvName.setText(name);
        ivIcon.setImageResource(iconRes);
        setStarRating(layoutStars, initialRating);
    }

    // Add stars dynamically if container is empty (for food)
    private void addStarsToLayout(LinearLayout container) {
        container.removeAllViews();
        for (int i = 1; i <= 5; i++) {
            ImageView star = new ImageView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    (int) getResources().getDisplayMetrics().density * 32,
                    (int) getResources().getDisplayMetrics().density * 32);
            if (i > 1) {
                int margin = (int) (8 * getResources().getDisplayMetrics().density);
                params.setMargins(margin, 0, 0, 0); // left, top, right, bottom
            }
            star.setLayoutParams(params);
            star.setImageResource(R.drawable.ic_star_filled);
            star.setColorFilter(android.graphics.Color.parseColor("#FFC107"));
            star.setTag(i);
            container.addView(star);
        }
    }

    private void setupStarClick(LinearLayout starContainer, OnRatingChangeListener listener) {
        for (int i = 0; i < starContainer.getChildCount(); i++) {
            View child = starContainer.getChildAt(i);
            if (child instanceof ImageView) {
                child.setOnClickListener(v -> {
                    try {
                        int rating = Integer.parseInt(v.getTag().toString());
                        setStarRating(starContainer, rating);
                        if (listener != null)
                            listener.onRatingChanged(rating);
                    } catch (NumberFormatException e) {
                        Log.e("WriteReview", "Invalid star tag", e);
                    }
                });
            }
        }
    }

    private void setStarRating(LinearLayout starContainer, int rating) {
        for (int i = 0; i < starContainer.getChildCount(); i++) {
            View child = starContainer.getChildAt(i);
            if (child instanceof ImageView) {
                try {
                    int tag = Integer.parseInt(child.getTag().toString());
                    ImageView iv = (ImageView) child;
                    if (tag <= rating) {
                        iv.setColorFilter(android.graphics.Color.parseColor("#FFC107")); // Yellow
                    } else {
                        iv.setColorFilter(android.graphics.Color.parseColor("#E0E0E0")); // Gray
                    }
                } catch (NumberFormatException e) {
                    Log.e("WriteReview", "Invalid star tag in setStarRating", e);
                }
            }
        }
    }

    private void updateOverallText(int rating) {
        String text = "";
        switch (rating) {
            case 5:
                text = "Tuyệt vời";
                break;
            case 4:
                text = "Tốt";
                break;
            case 3:
                text = "Bình thường";
                break;
            case 2:
                text = "Kém";
                break;
            case 1:
                text = "Tệ";
                break;
        }
        tvOverallRatingText.setText(text);
    }

    private void submitReview() {
        String comment = etComment.getText().toString().trim();
        if (comment.length() < 30) {
            Toast.makeText(this, "Vui lòng nhập tối thiểu 30 ký tự", Toast.LENGTH_SHORT).show();
            return;
        }

        // Build request
        ReviewRequest request = new ReviewRequest();
        request.setBookingId(bookingId);
        request.setPartnerId(partnerId);
        request.setOverallRating(overallRating);
        request.setComment(comment);
        request.setIsAnonymous(cbAnonymous.isChecked());

        List<ReviewRequest.CategoryRatingRequest> catRatings = new ArrayList<>();
        catRatings.add(new ReviewRequest.CategoryRatingRequest("CLEANLINESS", ratingCleaning));
        catRatings.add(new ReviewRequest.CategoryRatingRequest("SERVICE", ratingService));
        catRatings.add(new ReviewRequest.CategoryRatingRequest("ROOM_COMFORT", ratingAmenities)); // Matches "Tiện nghi
                                                                                                  // phòng"
                                                                                                  // phòng"
        catRatings.add(new ReviewRequest.CategoryRatingRequest("LOCATION", ratingLocation));

        if (hasFood) {
            catRatings.add(new ReviewRequest.CategoryRatingRequest("FOOD", foodRating));
        }

        request.setCategoryRatings(catRatings);
        request.setMediaList(new ArrayList<>()); // No media for now

        // Call API
        TokenManager tokenManager = TokenManager.getInstance();
        ApiService apiService = ApiClient.getInstance().getApiService();
        apiService.createReview(tokenManager.getUserId(), request).enqueue(new Callback<ReviewResponse>() {
            @Override
            public void onResponse(Call<ReviewResponse> call, Response<ReviewResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(WriteReviewActivity.this, "Gửi đánh giá thành công!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(WriteReviewActivity.this, "Gửi đánh giá thất bại: " + response.code(),
                            Toast.LENGTH_SHORT).show();
                    Log.e("WriteReview", "Error: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<ReviewResponse> call, Throwable t) {
                Toast.makeText(WriteReviewActivity.this, "Lỗi kết nối", Toast.LENGTH_SHORT).show();
                Log.e("WriteReview", "Failure", t);
            }
        });
    }

    interface OnRatingChangeListener {
        void onRatingChanged(int rating);
    }
}
