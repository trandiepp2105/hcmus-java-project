package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.partner.PartnerResponse;
import com.hotello.androidclient.dto.room.RoomResponse;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;
import com.hotello.androidclient.ui.adapter.RoomAdapter;
import com.hotello.androidclient.utils.RecentlyViewedManager;
import com.hotello.androidclient.data.model.RecentlyViewedHotel;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RoomListActivity extends BaseActivity {

    private static final String TAG = "RoomListActivity";

    // Intent extras
    private Integer partnerId;
    private String hotelName;
    private int searchNights = 1;
    private int searchGuestCount = 2;
    private int searchRoomCount = 1;
    private String searchCheckInDate;
    private String searchCheckOutDate;

    // Views - Header
    private TextView tvHotelNameOverlay;
    private TextView tvCategoryBadge;
    private TextView tvRatingScore;
    private TextView tvRatingLabel;
    private TextView tvReviewCount;
    private TextView tvAddressCity;
    private TextView tvPhotoCount;
    private TextView tvStarRating;
    private ImageView btnBack;

    // Views - Custom Tabs (5 tabs now)
    private HorizontalScrollView tabBarContainer;
    private TextView tabReviews;
    private TextView tabCoupon;
    private TextView tabRooms;
    private TextView tabLocation;
    private TextView tabPolicy;

    // Views - Sections
    private View sectionOverview;
    private View sectionReviews;
    private View sectionCoupons;
    private View sectionRooms;
    private View sectionLocation;
    private View sectionPolicy;

    // Views - Location Tab
    private TextView tvFullAddress;

    // Views - Content
    private NestedScrollView nestedScrollView;
    private TextView tvHotelDescription;

    // Views - Bottom Bar
    private View stickyBottomBar;
    private View bannerWarning;
    private View btnCloseBanner;
    private TextView tvBottomPrice;
    private TextView tvBottomPriceDetail;
    private Button btnChooseRoom;

    // API
    private ApiService apiService;
    private PartnerResponse hotelData;

    // Adapters
    private com.hotello.androidclient.ui.adapter.RoomTypeAdapter roomTypeAdapter;
    private RecyclerView rvRooms;

    private com.hotello.androidclient.ui.adapter.ReviewAdapter reviewAdapter;
    private RecyclerView rvReviews;

    // Image Gallery
    private androidx.viewpager2.widget.ViewPager2 vpHotelImages;
    private LinearLayout llPageIndicators;
    private com.hotello.androidclient.ui.adapter.ImagePagerAdapter imagePagerAdapter;
    private android.os.Handler autoScrollHandler;
    private Runnable autoScrollRunnable;

    // Scroll Spy State
    private int currentTabIndex = 0;
    private boolean isScrollingProgrammatically = false;
    private boolean isTabBarVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        // Get intent data
        if (getIntent() != null) {
            String hotelIdStr = getIntent().getStringExtra("HOTEL_ID");
            if (hotelIdStr != null && !hotelIdStr.isEmpty()) {
                try {
                    partnerId = Integer.parseInt(hotelIdStr);
                } catch (NumberFormatException e) {
                    Log.e(TAG, "Invalid hotel ID: " + hotelIdStr);
                }
            }
            hotelName = getIntent().getStringExtra("HOTEL_NAME");
            searchNights = getIntent().getIntExtra("NIGHTS", 1);
            searchNights = getIntent().getIntExtra("NIGHTS", 1);
            searchGuestCount = getIntent().getIntExtra("GUEST_COUNT", 2);
            searchRoomCount = getIntent().getIntExtra("ROOM_COUNT", 1);
            searchCheckInDate = getIntent().getStringExtra("CHECK_IN_DATE");
            searchCheckOutDate = getIntent().getStringExtra("CHECK_OUT_DATE");
        }

        apiService = ApiClient.getInstance().getApiService();

        initializeViews();
        setupToolbar();
        setupCustomTabs();
        setupListeners();
        setupScrollListener();
        setupRoomAdapter();

        // Load hotel detail from API
        if (partnerId != null) {
            loadHotelDetail(partnerId);
        } else {
            Toast.makeText(this, "Lỗi: Không có ID khách sạn", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        // Header - Image Gallery
        vpHotelImages = findViewById(R.id.vp_hotel_images);
        llPageIndicators = findViewById(R.id.ll_page_indicators);

        tvHotelNameOverlay = findViewById(R.id.tv_hotel_name_overlay);
        tvCategoryBadge = findViewById(R.id.tv_category_badge);
        tvRatingScore = findViewById(R.id.tv_rating_score);
        tvRatingLabel = findViewById(R.id.tv_rating_label);
        tvReviewCount = findViewById(R.id.tv_review_count);
        tvAddressCity = findViewById(R.id.tv_address_city);
        tvPhotoCount = findViewById(R.id.tv_photo_count);
        tvStarRating = findViewById(R.id.tv_star_rating);
        btnBack = findViewById(R.id.btn_back);

        // Tab Bar Container and Tabs (5 tabs)
        tabBarContainer = findViewById(R.id.tab_bar_container);
        tabReviews = findViewById(R.id.tab_reviews);
        tabCoupon = findViewById(R.id.tab_coupon);
        tabRooms = findViewById(R.id.tab_rooms);
        tabLocation = findViewById(R.id.tab_location);
        tabPolicy = findViewById(R.id.tab_policy);

        // Sections
        sectionOverview = findViewById(R.id.section_overview);
        sectionReviews = findViewById(R.id.section_reviews);
        sectionCoupons = findViewById(R.id.section_coupons);
        sectionRooms = findViewById(R.id.section_rooms);
        sectionLocation = findViewById(R.id.section_location);
        sectionPolicy = findViewById(R.id.section_policy);

        // Location section views - find within included layout
        tvFullAddress = sectionLocation.findViewById(R.id.tv_full_address);

        // Content
        nestedScrollView = findViewById(R.id.nested_scroll_view);
        tvHotelDescription = findViewById(R.id.tv_hotel_description);

        // Bottom Bar - hide booking button as booking is per room type item now
        // Bottom Bar
        stickyBottomBar = findViewById(R.id.sticky_bottom_bar);
        bannerWarning = findViewById(R.id.banner_warning);
        btnCloseBanner = findViewById(R.id.btn_close_banner);
        tvBottomPrice = findViewById(R.id.tv_bottom_price);
        tvBottomPriceDetail = findViewById(R.id.tv_bottom_price_detail);
        btnChooseRoom = findViewById(R.id.btn_choose_room);

        // Hide banner on close click
        btnCloseBanner.setOnClickListener(v -> bannerWarning.setVisibility(View.GONE));

        // RecyclerView
        rvRooms = findViewById(R.id.rv_rooms);
        rvReviews = findViewById(R.id.rv_reviews);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    private void setupCustomTabs() {
        // Set click listeners for each tab - scroll to section
        tabReviews.setOnClickListener(v -> scrollToSection(0)); // Đánh giá
        tabCoupon.setOnClickListener(v -> scrollToSection(1)); // Coupon
        tabRooms.setOnClickListener(v -> scrollToSection(2)); // Phòng
        tabLocation.setOnClickListener(v -> scrollToSection(3)); // Vị trí
        tabPolicy.setOnClickListener(v -> scrollToSection(4)); // Chính sách

        // Select default tab (Đánh giá)
        highlightTab(0);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        findViewById(R.id.btn_show_map).setOnClickListener(v -> {
            scrollToSection(3); // Location
        });

        btnChooseRoom.setOnClickListener(v -> {
            scrollToSection(2); // Rooms
        });
    }

    /**
     * Setup scroll listener for:
     * 1. Auto-highlighting tabs based on scroll position
     * 2. Showing/hiding tab bar when reaching reviews section
     */
    private void setupScrollListener() {
        nestedScrollView.setOnScrollChangeListener(
                (NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                    // Check if we should show/hide tab bar
                    updateTabBarVisibility(scrollY);

                    // Check if we should show/hide bottom footer (Sticky bar)
                    updateBottomBarVisibility(scrollY);

                    if (isScrollingProgrammatically) {
                        return; // Ignore scroll events during programmatic scroll
                    }

                    // Determine which section is currently visible
                    int visibleSection = getVisibleSection(scrollY);
                    if (visibleSection != currentTabIndex) {
                        currentTabIndex = visibleSection;
                        highlightTab(currentTabIndex);
                    }
                });
    }

    /**
     * Show/Hide sticky bottom bar depending on whether we reached the rooms section
     */
    private void updateBottomBarVisibility(int scrollY) {
        if (sectionRooms == null || stickyBottomBar == null)
            return;

        // If we haven't reached the rooms section yet, show the footer
        // Use a small offset so it disappears just as rooms come into view
        int threshold = sectionRooms.getTop() - 300;

        boolean shouldShow = scrollY < threshold;

        if (shouldShow && stickyBottomBar.getVisibility() != View.VISIBLE) {
            stickyBottomBar.setVisibility(View.VISIBLE);
        } else if (!shouldShow && stickyBottomBar.getVisibility() == View.VISIBLE) {
            stickyBottomBar.setVisibility(View.GONE);
        }
    }

    /**
     * Show tab bar when scrolling to reviews section or below, hide when above
     */
    private void updateTabBarVisibility(int scrollY) {
        if (sectionReviews == null)
            return;

        // Show tab bar when reaching reviews section
        boolean shouldShowTabBar = scrollY >= (sectionReviews.getTop() - 200);

        if (shouldShowTabBar && !isTabBarVisible) {
            tabBarContainer.setVisibility(View.VISIBLE);
            isTabBarVisible = true;
        } else if (!shouldShowTabBar && isTabBarVisible) {
            tabBarContainer.setVisibility(View.GONE);
            isTabBarVisible = false;
        }
    }

    /**
     * Get the index of the section currently visible based on scroll position
     */
    private int getVisibleSection(int scrollY) {
        int threshold = 100; // Pixels from top to consider "active"

        // Check from bottom to top to prioritize lower sections
        if (sectionPolicy != null && sectionPolicy.getTop() - scrollY < threshold) {
            return 4; // Policy
        } else if (sectionLocation != null && sectionLocation.getTop() - scrollY < threshold) {
            return 3; // Location
        } else if (sectionRooms != null && sectionRooms.getTop() - scrollY < threshold) {
            return 2; // Rooms
        } else if (sectionCoupons != null && sectionCoupons.getTop() - scrollY < threshold) {
            return 1; // Coupons
        } else {
            return 0; // Reviews (default)
        }
    }

    /**
     * Scroll to a specific section
     */
    private void scrollToSection(int sectionIndex) {
        isScrollingProgrammatically = true;
        currentTabIndex = sectionIndex;

        View targetSection = null;
        switch (sectionIndex) {
            case 0:
                targetSection = sectionReviews; // Đánh giá
                break;
            case 1:
                targetSection = sectionCoupons; // Coupon
                break;
            case 2:
                targetSection = sectionRooms; // Phòng
                // Special handling for Rooms: Scroll so the bottom of the first item is near
                // the bottom of the screen
                if (rvRooms != null && rvRooms.getLayoutManager() != null) {
                    View firstItem = rvRooms.getLayoutManager().findViewByPosition(0);
                    if (firstItem != null) {
                        // Calculate standard top scroll first
                        int standardTop = targetSection.getTop();

                        // Calculate absolute bottom of the first item
                        // sectionRooms top + rvRooms top + item bottom
                        int absoluteItemBottom = targetSection.getTop() + rvRooms.getTop() + firstItem.getBottom();

                        // Calculate target scroll Y: Place item bottom at (ScreenHeight - 150dp)
                        // 150dp margin ensures it's "a little bit" from bottom and clears any barriers
                        int viewportHeight = nestedScrollView.getHeight();
                        int margin = (int) (150 * getResources().getDisplayMetrics().density);

                        int smartTargetY = absoluteItemBottom - viewportHeight + margin;

                        // Ensure we don't scroll ABOVE the section top (showing too much previous
                        // content)
                        if (smartTargetY < targetSection.getTop()) {
                            smartTargetY = targetSection.getTop();
                        }

                        // Ensure we don't scroll ABOVE the section top (showing too much previous
                        // content is fine, but let's be sane)
                        // Actually, if content is short, smartTargetY might be very small (scrolling
                        // up).
                        // Let's us use smartTargetY directly.
                        // plus 200 dp to make sure it's not too close to the bottom
                        final int finalSmartY = smartTargetY + (int) (200 * getResources().getDisplayMetrics().density);
                        nestedScrollView.post(() -> {
                            nestedScrollView.smoothScrollTo(0, finalSmartY);
                            nestedScrollView.postDelayed(() -> isScrollingProgrammatically = false, 500);
                        });

                        highlightTab(sectionIndex);
                        return; // Exit early as we handled the scroll
                    }
                }
                break;
            case 3:
                targetSection = sectionLocation; // Vị trí
                break;
            case 4:
                targetSection = sectionPolicy; // Chính sách
                break;
        }

        if (targetSection != null) {
            final View finalTarget = targetSection;
            nestedScrollView.post(() -> {
                nestedScrollView.smoothScrollTo(0, finalTarget.getTop());
                // Reset flag after scroll completes
                nestedScrollView.postDelayed(() -> isScrollingProgrammatically = false, 500);
            });
        }

        highlightTab(sectionIndex);
    }

    /**
     * Highlight the selected tab
     */
    private void highlightTab(int tabIndex) {
        // Reset all tabs to default style
        tabReviews.setTextColor(0xFF444444);
        tabReviews.setTypeface(null, android.graphics.Typeface.NORMAL);

        tabCoupon.setTextColor(0xFF444444);
        tabCoupon.setTypeface(null, android.graphics.Typeface.NORMAL);

        tabRooms.setTextColor(0xFF444444);
        tabRooms.setTypeface(null, android.graphics.Typeface.NORMAL);

        tabLocation.setTextColor(0xFF444444);
        tabLocation.setTypeface(null, android.graphics.Typeface.NORMAL);

        tabPolicy.setTextColor(0xFF444444);
        tabPolicy.setTypeface(null, android.graphics.Typeface.NORMAL);

        // Highlight selected tab based on section index
        TextView selectedTab = null;
        switch (tabIndex) {
            case 0:
                selectedTab = tabReviews; // Đánh giá
                break;
            case 1:
                selectedTab = tabCoupon; // Coupon
                break;
            case 2:
                selectedTab = tabRooms; // Phòng
                break;
            case 3:
                selectedTab = tabLocation; // Vị trí
                break;
            case 4:
                selectedTab = tabPolicy; // Chính sách
                break;
        }

        if (selectedTab != null) {
            selectedTab.setTextColor(0xFF007AFF); // Blue
            selectedTab.setTypeface(null, android.graphics.Typeface.BOLD);
        }
    }

    /**
     * Load hotel detail from Partner API
     */
    private void loadHotelDetail(Integer partnerId) {
        Log.d(TAG, "Loading hotel detail for ID: " + partnerId);

        apiService.getPartnerById(partnerId).enqueue(new Callback<PartnerResponse>() {
            @Override
            public void onResponse(Call<PartnerResponse> call, Response<PartnerResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    hotelData = response.body();
                    displayHotelInfo(hotelData);
                } else {
                    Log.e(TAG, "Failed to load hotel: " + response.code());
                    Toast.makeText(RoomListActivity.this,
                            "Không thể tải thông tin khách sạn", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PartnerResponse> call, Throwable t) {
                Log.e(TAG, "API call failed", t);
                Toast.makeText(RoomListActivity.this,
                        "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Setup room type RecyclerView and adapter
     */
    private void setupRoomAdapter() {
        roomTypeAdapter = new com.hotello.androidclient.ui.adapter.RoomTypeAdapter(this);
        rvRooms.setLayoutManager(new LinearLayoutManager(this));
        rvRooms.setAdapter(roomTypeAdapter);

        roomTypeAdapter.setOnRoomTypeClickListener(
                new com.hotello.androidclient.ui.adapter.RoomTypeAdapter.OnRoomTypeClickListener() {
                    @Override
                    public void onBookRoomTypeClick(com.hotello.androidclient.dto.roomtype.RoomTypeResponse roomType) {
                        if (roomType.isAvailable()) {
                            // Navigate to OrderActivity with room type info
                            Intent intent = new Intent(RoomListActivity.this, OrderActivity.class);
                            intent.putExtra("ROOM_TYPE_ID", String.valueOf(roomType.getId()));
                            intent.putExtra("ROOM_NAME", roomType.getTypeName());
                            intent.putExtra("HOTEL_ID", String.valueOf(partnerId));
                            intent.putExtra("HOTEL_NAME", hotelData != null ? hotelData.getPartnerName() : "");
                            intent.putExtra("ROOM_PRICE",
                                    roomType.getPrice() != null ? roomType.getPrice().toString() : "0");
                            intent.putExtra("ROOM_BASE_PRICE",
                                    roomType.getBasePrice() != null ? roomType.getBasePrice().toString() : "0");

                            // Pass capacity and description
                            intent.putExtra(OrderActivity.EXTRA_BASE_CAPACITY,
                                    roomType.getBaseCapacity() != null ? roomType.getBaseCapacity() : 2);
                            intent.putExtra(OrderActivity.EXTRA_MAX_CAPACITY,
                                    roomType.getMaxCapacity() != null ? roomType.getMaxCapacity() : 4);
                            // Default guest count to base capacity
                            intent.putExtra(OrderActivity.EXTRA_GUEST_COUNT, searchGuestCount);
                            intent.putExtra(OrderActivity.EXTRA_ROOM_DESCRIPTION, roomType.getDescription());
                            intent.putExtra("CHECK_IN_DATE", searchCheckInDate);
                            intent.putExtra("CHECK_OUT_DATE", searchCheckOutDate);
                            intent.putExtra("NIGHTS", searchNights);

                            startActivity(intent);
                        }
                    }

                    @Override
                    public void onRoomTypeClick(com.hotello.androidclient.dto.roomtype.RoomTypeResponse roomType) {
                        // Navigate to RoomDetailActivity
                        Intent intent = new Intent(RoomListActivity.this, RoomDetailActivity.class);
                        intent.putExtra("ROOM_ID", String.valueOf(roomType.getId()));
                        intent.putExtra("ROOM_NAME", roomType.getTypeName());
                        intent.putExtra("HOTEL_ID", String.valueOf(partnerId));

                        // Pass search criteria
                        intent.putExtra("CHECK_IN_DATE", searchCheckInDate);
                        intent.putExtra("CHECK_OUT_DATE", searchCheckOutDate);
                        intent.putExtra("NIGHTS", searchNights);
                        intent.putExtra(OrderActivity.EXTRA_GUEST_COUNT, searchGuestCount);

                        startActivity(intent);
                    }
                });
    }

    /**
     * Setup review RecyclerView and adapter with horizontal scroll
     */
    private void setupReviewAdapter() {
        reviewAdapter = new com.hotello.androidclient.ui.adapter.ReviewAdapter(this);
        // Use horizontal layout for preview carousel
        LinearLayoutManager horizontalLayoutManager = new LinearLayoutManager(
                this, LinearLayoutManager.HORIZONTAL, false);
        rvReviews.setLayoutManager(horizontalLayoutManager);
        rvReviews.setAdapter(reviewAdapter);

        // Setup "Xem tất cả" click listener
        TextView btnViewAll = findViewById(R.id.btn_view_all_reviews);
        if (btnViewAll != null) {
            btnViewAll.setOnClickListener(v -> {
                // Open ReviewActivity with partner ID
                Intent intent = new Intent(this, ReviewActivity.class);
                intent.putExtra("PARTNER_ID", partnerId);
                intent.putExtra("HOTEL_NAME", tvHotelNameOverlay.getText().toString());
                startActivity(intent);
            });
        }
    }

    /**
     * Load room types for this hotel from API
     */
    private void loadRooms(Integer partnerId) {
        Log.d(TAG, "Loading room types for partner ID: " + partnerId);

        Log.d(TAG, "Loading room types for partner ID: " + partnerId + " (Guests: " + searchGuestCount + ", Nights: "
                + searchNights + ")");

        apiService.getRoomTypesByPartnerId(partnerId, searchGuestCount, searchNights)
                .enqueue(new Callback<List<com.hotello.androidclient.dto.roomtype.RoomTypeResponse>>() {
                    @Override
                    public void onResponse(Call<List<com.hotello.androidclient.dto.roomtype.RoomTypeResponse>> call,
                            Response<List<com.hotello.androidclient.dto.roomtype.RoomTypeResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<com.hotello.androidclient.dto.roomtype.RoomTypeResponse> roomTypes = response.body();
                            roomTypeAdapter.setRoomTypes(roomTypes);

                            // Update bottom bar price with cheapest room type
                            updateBottomPriceFromRoomTypes(roomTypes);

                            // Save to recent history with real prices
                            saveHotelToHistory(hotelData, roomTypes, null);

                            Log.d(TAG, "Loaded " + roomTypes.size() + " room types");
                        } else {
                            Log.e(TAG, "Failed to load room types: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<com.hotello.androidclient.dto.roomtype.RoomTypeResponse>> call,
                            Throwable t) {
                        Log.e(TAG, "API call failed", t);
                    }
                });
    }

    /**
     * Load review statistics for this hotel from API
     */
    private void loadReviewStats(Integer partnerId) {
        apiService.getReviewStatistics(partnerId)
                .enqueue(new Callback<com.hotello.androidclient.dto.review.ReviewStatisticsResponse>() {
                    @Override
                    public void onResponse(Call<com.hotello.androidclient.dto.review.ReviewStatisticsResponse> call,
                            Response<com.hotello.androidclient.dto.review.ReviewStatisticsResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            com.hotello.androidclient.dto.review.ReviewStatisticsResponse stats = response.body();
                            updateRatingUI(stats);
                        }
                    }

                    @Override
                    public void onFailure(Call<com.hotello.androidclient.dto.review.ReviewStatisticsResponse> call,
                            Throwable t) {
                        Log.e(TAG, "Failed to load review stats", t);
                    }
                });
    }

    private void updateRatingUI(com.hotello.androidclient.dto.review.ReviewStatisticsResponse stats) {
        if (stats == null)
            return;

        Double rating = stats.getOverallRating();
        Long count = stats.getTotalReviews();

        if (rating != null) {
            tvRatingScore.setText(String.format(Locale.US, "%.1f", rating) + "/5");

            // Set label
            if (rating >= 4.5)
                tvRatingLabel.setText("Tuyệt vời");
            else if (rating >= 4.0)
                tvRatingLabel.setText("Rất tốt");
            else if (rating >= 3.5)
                tvRatingLabel.setText("Tốt");
            else if (rating >= 2.5)
                tvRatingLabel.setText("Bình thường");
            else
                tvRatingLabel.setText("Kém");

            // Set stars based on rating (approximate)
            int stars = (int) Math.round(rating);
            StringBuilder starStr = new StringBuilder();
            for (int i = 0; i < stars; i++)
                starStr.append("⭐");
            tvStarRating.setText(starStr.toString());
        } else {
            tvRatingScore.setText("N/A");
            tvRatingLabel.setText("");
            tvStarRating.setText("");
        }

        if (count != null) {
            tvReviewCount.setText(count + " đánh giá  ›");
        }

        // Update History with real stats
        if (hotelData != null) {
            hotelData.getAddress(); // dummy access to keep strict unused variable check happy if any
            saveHotelToHistory(hotelData, null, stats);
        }
    }

    /**
     * Load reviews for this hotel from API
     */
    private void loadReviews(Integer partnerId) {
        // Also load stats
        loadReviewStats(partnerId);

        Log.d(TAG, "Loading reviews for partner ID: " + partnerId);

        apiService.getReviewsByPartnerId(partnerId)
                .enqueue(new Callback<List<com.hotello.androidclient.dto.review.ReviewResponse>>() {
                    @Override
                    public void onResponse(Call<List<com.hotello.androidclient.dto.review.ReviewResponse>> call,
                            Response<List<com.hotello.androidclient.dto.review.ReviewResponse>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<com.hotello.androidclient.dto.review.ReviewResponse> reviews = response.body();
                            reviewAdapter.setReviews(reviews);
                            Log.d(TAG, "Loaded " + reviews.size() + " reviews");
                        } else {
                            Log.e(TAG, "Failed to load reviews: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<com.hotello.androidclient.dto.review.ReviewResponse>> call,
                            Throwable t) {
                        Log.e(TAG, "API call failed", t);
                    }
                });
    }

    /**
     * Update bottom bar with cheapest room price
     */
    private void updateBottomPrice(List<RoomResponse> rooms) {
        if (rooms == null || rooms.isEmpty()) {
            return;
        }

        // Find cheapest room
        java.math.BigDecimal minPrice = rooms.stream()
                .map(RoomResponse::getRoomTypePrice)
                .filter(price -> price != null)
                .min(java.math.BigDecimal::compareTo)
                .orElse(null);

        if (minPrice != null) {
            NumberFormat formatter = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
            tvBottomPrice.setText(formatter.format(minPrice) + " đ");
            tvBottomPriceDetail.setText("/ đêm");
        }
    }

    /**
     * Update bottom bar with cheapest room type price
     */
    private void updateBottomPriceFromRoomTypes(
            List<com.hotello.androidclient.dto.roomtype.RoomTypeResponse> roomTypes) {
        if (roomTypes == null || roomTypes.isEmpty()) {
            return;
        }

        // Find cheapest available room type
        java.math.BigDecimal minPrice = roomTypes.stream()
                .filter(rt -> rt.isAvailable())
                .map(com.hotello.androidclient.dto.roomtype.RoomTypeResponse::getPrice)
                .filter(price -> price != null)
                .min(java.math.BigDecimal::compareTo)
                .orElse(null);

        if (minPrice != null) {
            NumberFormat formatter = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
            tvBottomPrice.setText(formatter.format(minPrice) + " đ");

            // Calculate total price: Price * Nights * Tax (1.1) * Room Count
            // Note: minPrice here is per night per room (discounted)
            java.math.BigDecimal total = minPrice
                    .multiply(java.math.BigDecimal.valueOf(searchNights))
                    .multiply(java.math.BigDecimal.valueOf(searchRoomCount))
                    .multiply(java.math.BigDecimal.valueOf(1.1)); // 10% Tax

            String totalStr = formatter.format(total);
            tvBottomPriceDetail.setText("Tổng giá " + totalStr + " VND cho " + searchRoomCount + " phòng");
        }
    }

    /**
     * Display hotel information in header and sections
     */
    private void displayHotelInfo(PartnerResponse hotel) {
        // Hotel name
        if (hotel.getPartnerName() != null) {
            tvHotelNameOverlay.setText(hotel.getPartnerName());
        }

        // Setup image gallery
        setupImageGallery();

        // Load partner images from API
        if (partnerId != null) {
            loadPartnerImages(partnerId);
        } else {
            // Fallback to primary image only
            java.util.List<String> imageUrls = new java.util.ArrayList<>();
            if (hotel.getPrimaryImageUrl() != null && !hotel.getPrimaryImageUrl().isEmpty()) {
                imageUrls.add(hotel.getPrimaryImageUrl());
            }
            loadHotelImages(imageUrls);
        }

        // Address - display full address
        if (hotel.getFullAddress() != null && !hotel.getFullAddress().isEmpty()) {
            tvAddressCity.setText(hotel.getFullAddress());
        } else if (hotel.getProvince() != null) {
            tvAddressCity.setText(hotel.getProvince());
        }

        // Hotel description
        if (hotel.getDescription() != null && !hotel.getDescription().isEmpty()) {
            tvHotelDescription.setText(hotel.getDescription());
        }

        // Location section - set full address
        if (tvFullAddress != null && hotel.getFullAddress() != null && !hotel.getFullAddress().isEmpty()) {
            tvFullAddress.setText("📍 " + hotel.getFullAddress());
        }

        // Mock rating removed - will be populated by loadReviewStats
        // tvRatingScore.setText("8.2");
        // tvRatingLabel.setText("Rất tốt");
        // tvReviewCount.setText("131 đánh giá");

        // Category
        tvCategoryBadge.setText("Khách sạn");

        // Photo count (will be updated when images load)
        tvPhotoCount.setText("1/--");

        Log.d(TAG, "Hotel info displayed: " + hotel.getPartnerName());

        // Setup and load reviews
        setupReviewAdapter();

        // Load rooms and reviews for this hotel
        if (partnerId != null) {
            loadRooms(partnerId);
            loadReviews(partnerId);
            Log.d(TAG, "Loading rooms and reviews for partner: " + partnerId);
        }

    }

    private void saveHotelToHistory(PartnerResponse hotel,
            List<com.hotello.androidclient.dto.roomtype.RoomTypeResponse> roomTypes) {
        saveHotelToHistory(hotel, roomTypes, null);
    }

    private void saveHotelToHistory(PartnerResponse hotel,
            List<com.hotello.androidclient.dto.roomtype.RoomTypeResponse> roomTypes,
            com.hotello.androidclient.dto.review.ReviewStatisticsResponse stats) {
        if (hotel == null)
            return;

        try {
            RecentlyViewedManager manager = new RecentlyViewedManager(this);
            RecentlyViewedHotel recent = new RecentlyViewedHotel();
            recent.setPartnerId(hotel.getPartnerId());
            recent.setName(hotel.getPartnerName());
            recent.setPrimaryImageUrl(hotel.getPrimaryImageUrl());
            recent.setAddress(hotel.getProvince()); // or getFullAddress

            // Rating
            if (stats != null && stats.getOverallRating() != null) {
                recent.setRating(stats.getOverallRating());
                recent.setReviewCount(stats.getTotalReviews() != null ? stats.getTotalReviews().intValue() : 0);
            } else {
                // If stats are not provided, try to use values from PartnerResponse
                if (hotel.getRating() != null) {
                    recent.setRating(hotel.getRating());
                }
                if (hotel.getReviewCount() != null) {
                    recent.setReviewCount(hotel.getReviewCount().intValue());
                }
            }

            // Calculate Price from Room Types
            double minPrice = 0;
            double basePrice = 0;

            if (roomTypes != null && !roomTypes.isEmpty()) {
                com.hotello.androidclient.dto.roomtype.RoomTypeResponse cheapestRoom = roomTypes.stream()
                        .filter(rt -> rt.isAvailable())
                        .min((r1, r2) -> {
                            java.math.BigDecimal p1 = r1.getPrice() != null ? r1.getPrice()
                                    : java.math.BigDecimal.valueOf(Double.MAX_VALUE);
                            java.math.BigDecimal p2 = r2.getPrice() != null ? r2.getPrice()
                                    : java.math.BigDecimal.valueOf(Double.MAX_VALUE);
                            return p1.compareTo(p2);
                        })
                        .orElse(null);

                if (cheapestRoom != null) {
                    minPrice = cheapestRoom.getPrice() != null ? cheapestRoom.getPrice().doubleValue() : 0;
                    basePrice = cheapestRoom.getBasePrice() != null ? cheapestRoom.getBasePrice().doubleValue()
                            : (minPrice * 1.1);
                }
            }

            recent.setPrice(minPrice);
            recent.setBasePrice(basePrice);

            manager.addHotel(recent);
            Log.d(TAG, "Saved hotel to history: " + hotel.getPartnerName() + " with price: " + minPrice);
        } catch (Exception e) {
            Log.e(TAG, "Error saving to history", e);
        }
    }

    /**
     * Load all partner images from API
     */
    private void loadPartnerImages(Integer partnerId) {
        apiService.getPartnerImages(partnerId).enqueue(new retrofit2.Callback<java.util.List<String>>() {
            @Override
            public void onResponse(retrofit2.Call<java.util.List<String>> call,
                    retrofit2.Response<java.util.List<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    java.util.List<String> imageUrls = response.body();
                    Log.d(TAG, "Loaded " + imageUrls.size() + " partner images");

                    if (!imageUrls.isEmpty()) {
                        loadHotelImages(imageUrls);
                    } else {
                        // Use default placeholder if no images
                        loadHotelImages(new java.util.ArrayList<>());
                    }
                } else {
                    Log.e(TAG, "Failed to load partner images: " + response.code());
                    loadHotelImages(new java.util.ArrayList<>());
                }
            }

            @Override
            public void onFailure(retrofit2.Call<java.util.List<String>> call, Throwable t) {
                Log.e(TAG, "Error loading partner images: " + t.getMessage());
                loadHotelImages(new java.util.ArrayList<>());
            }
        });
    }

    // ==================== Image Gallery Methods ====================

    /**
     * Initialize image gallery ViewPager2 and indicators
     */
    private void setupImageGallery() {
        imagePagerAdapter = new com.hotello.androidclient.ui.adapter.ImagePagerAdapter(this);
        vpHotelImages.setAdapter(imagePagerAdapter);

        // Setup auto-scroll
        setupAutoScroll();

        // Listen for page changes to update indicators
        vpHotelImages.registerOnPageChangeCallback(new androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updatePageIndicators(position);
                updatePhotoCount(position);
            }
        });
    }

    /**
     * Load hotel images into gallery
     */
    private void loadHotelImages(java.util.List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) {
            // Use default images if none provided
            imageUrls = new java.util.ArrayList<>();
            imageUrls.add(""); // Will show placeholder in adapter
        }

        imagePagerAdapter.setImages(imageUrls);
        setupPageIndicators(imageUrls.size());
        updatePhotoCount(0);
    }

    /**
     * Setup page indicator dots
     */
    private void setupPageIndicators(int count) {
        llPageIndicators.removeAllViews();

        ImageView[] indicators = new ImageView[count];
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(4, 0, 4, 0);

        for (int i = 0; i < indicators.length; i++) {
            indicators[i] = new ImageView(this);
            indicators[i].setImageDrawable(getDrawable(R.drawable.indicator_inactive));
            indicators[i].setLayoutParams(params);
            llPageIndicators.addView(indicators[i]);
        }

        // Set first indicator as active
        if (indicators.length > 0) {
            indicators[0].setImageDrawable(getDrawable(R.drawable.indicator_active));
        }
    }

    /**
     * Update indicator dots when page changes
     */
    private void updatePageIndicators(int position) {
        int childCount = llPageIndicators.getChildCount();
        for (int i = 0; i < childCount; i++) {
            ImageView indicator = (ImageView) llPageIndicators.getChildAt(i);
            if (i == position) {
                indicator.setImageDrawable(getDrawable(R.drawable.indicator_active));
            } else {
                indicator.setImageDrawable(getDrawable(R.drawable.indicator_inactive));
            }
        }
    }

    /**
     * Update photo count text (e.g., "1/25")
     */
    private void updatePhotoCount(int currentPosition) {
        int totalImages = imagePagerAdapter.getItemCount();
        if (tvPhotoCount != null && totalImages > 0) {
            tvPhotoCount.setText((currentPosition + 1) + "/" + totalImages);
        }
    }

    /**
     * Setup auto-scroll for image gallery
     */
    private void setupAutoScroll() {
        autoScrollHandler = new android.os.Handler();
        autoScrollRunnable = new Runnable() {
            @Override
            public void run() {
                int currentItem = vpHotelImages.getCurrentItem();
                int totalItems = imagePagerAdapter.getItemCount();

                if (totalItems > 0) {
                    int nextItem = (currentItem + 1) % totalItems;
                    vpHotelImages.setCurrentItem(nextItem, true);
                }

                // Schedule next auto-scroll
                autoScrollHandler.postDelayed(this, 3000); // 3 seconds
            }
        };
    }

    /**
     * Start auto-scroll
     */
    private void startAutoScroll() {
        if (autoScrollHandler != null && autoScrollRunnable != null) {
            autoScrollHandler.postDelayed(autoScrollRunnable, 3000);
        }
    }

    /**
     * Stop auto-scroll
     */
    private void stopAutoScroll() {
        if (autoScrollHandler != null && autoScrollRunnable != null) {
            autoScrollHandler.removeCallbacks(autoScrollRunnable);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        startAutoScroll();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopAutoScroll();
    }
}
