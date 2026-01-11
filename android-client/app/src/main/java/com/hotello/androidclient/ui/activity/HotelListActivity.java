package com.hotello.androidclient.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.partner.PartnerResponse;
import com.hotello.androidclient.model.Hotel;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;
import com.hotello.androidclient.ui.adapter.HotelAdapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HotelListActivity extends BaseActivity implements HotelAdapter.OnHotelClickListener {

    private static final String TAG = "HotelListActivity";

    private RecyclerView rvHotels;
    private HotelAdapter hotelAdapter;
    private List<Hotel> hotelList;
    private ImageView btnSettings;
    private ImageView btnBack;
    private View headerContent;
    private View btnSort;
    private View btnFilter;
    private View dimOverlay;
    private View searchFilterOverlay;
    private View sortOptionsOverlay;
    private View filterOptionsOverlay;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private boolean isIncludingTax = true;
    private String currentSortOption = "popular";

    // Search parameters from Intent
    private String searchLocationText;
    private String searchProvince;
    private String searchDistrict;
    private String searchCheckInDate;
    private String searchCheckOutDate;
    private int searchNights = 1;
    private int searchRoomCount = 1;
    private int searchAdultCount = 2;
    private int searchChildCount = 0;
    private int totalHotelCount = 0;

    // Search filter temp variables
    private String tempSearchLocationText;
    private String tempSearchProvince;
    private String tempSearchDistrict;
    private String tempSearchCheckInDate;
    private String tempSearchCheckOutDate;
    private int tempSearchNights;
    private int tempSearchRoomCount;
    private int tempSearchAdultCount;
    private int tempSearchChildCount;
    private Long tempCheckInDateMillis;
    private Long tempCheckOutDateMillis;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hotel_list);

        apiService = ApiClient.getInstance().getApiService();

        initializeViews();
        setupRecyclerView();
        setupClickListeners();

        // Read search parameters from Intent
        Intent intent = getIntent();
        searchProvince = intent.getStringExtra("SEARCH_PROVINCE");
        searchDistrict = intent.getStringExtra("SEARCH_DISTRICT");
        searchLocationText = intent.getStringExtra("SEARCH_LOCATION_TEXT");
        searchCheckInDate = intent.getStringExtra("CHECK_IN_DATE");
        searchCheckOutDate = intent.getStringExtra("CHECK_OUT_DATE");
        searchNights = intent.getIntExtra("NIGHTS", 1);
        searchRoomCount = intent.getIntExtra("ROOM_COUNT", 1);
        searchAdultCount = intent.getIntExtra("ADULT_COUNT", 2);
        searchChildCount = intent.getIntExtra("CHILD_CHILD_COUNT", 0);

        // Use default values if not provided
        if (searchLocationText == null)
            searchLocationText = "Gần tôi";
        if (searchCheckInDate == null)
            searchCheckInDate = "Hôm nay";
        if (searchCheckOutDate == null)
            searchCheckOutDate = "Ngày mai";

        // Update header with search info
        updateHeaderText();

        // Load hotels with search filters
        loadHotelsFromApi(searchProvince, searchDistrict);
    }

    private void updateHeaderText() {
        // Find TextView in header for location, property count, and date
        View headerBar = findViewById(R.id.header_bar);
        if (headerBar != null) {
            TextView tvLocation = headerBar.findViewById(R.id.tv_location);
            TextView tvPropertyCount = headerBar.findViewById(R.id.tv_property_count);
            TextView tvDateSelection = headerBar.findViewById(R.id.tv_date_selection);

            if (tvLocation != null) {
                tvLocation.setText(searchLocationText);
            }
            if (tvPropertyCount != null) {
                tvPropertyCount.setText(String.format(java.util.Locale.forLanguageTag("vi"),
                        "(%d khách sạn)", totalHotelCount));
            }
            if (tvDateSelection != null) {
                String dateInfo = String.format(java.util.Locale.forLanguageTag("vi"),
                        "%d đêm, %d Phòng", searchNights, searchRoomCount);
                tvDateSelection.setText(dateInfo);
            }
        }
    }

    private void initializeViews() {
        rvHotels = findViewById(R.id.rv_hotels);
        btnSettings = findViewById(R.id.btn_settings);
        btnBack = findViewById(R.id.btn_back);
        headerContent = findViewById(R.id.header_content);
        btnSort = findViewById(R.id.btn_sort);
        btnFilter = findViewById(R.id.btn_filter);
        dimOverlay = findViewById(R.id.dim_overlay);
        searchFilterOverlay = findViewById(R.id.search_filter_overlay);
        sortOptionsOverlay = findViewById(R.id.sort_options_overlay);
        filterOptionsOverlay = findViewById(R.id.filter_options_overlay);
        // Note: progressBar and tvEmptyState are optional - may not exist in layout
    }

    private void setupClickListeners() {
        btnSettings.setOnClickListener(v -> showPriceDisplayOptions());
        btnBack.setOnClickListener(v -> onBackPressed());
        headerContent.setOnClickListener(v -> showSearchFilterOptions());
        btnSort.setOnClickListener(v -> showSortOptions());
        btnFilter.setOnClickListener(v -> showFilterOptions());
    }

    private void setupRecyclerView() {
        hotelList = new ArrayList<>();
        hotelAdapter = new HotelAdapter(hotelList, this);

        rvHotels.setLayoutManager(new LinearLayoutManager(this));
        rvHotels.setAdapter(hotelAdapter);
    }

    /**
     * Load hotels from Partner API with search filters
     */
    private void loadHotelsFromApi(String province, String district) {
        showLoading(true);

        // Call Partner Search API to get hotels with pricing (default: 2 guests)
        // Call Partner Search API to get hotels with pricing
        int guestCount = searchAdultCount;
        apiService.searchPartners(province, district, "ACTIVE", guestCount, searchNights)
                .enqueue(new Callback<List<PartnerResponse>>() {
                    @Override
                    public void onResponse(Call<List<PartnerResponse>> call, Response<List<PartnerResponse>> response) {
                        showLoading(false);

                        if (response.isSuccessful() && response.body() != null) {
                            List<PartnerResponse> partners = response.body();

                            // Store total count for search filter display
                            totalHotelCount = partners.size();

                            // Update header to show hotel count
                            updateHeaderText();

                            if (partners.isEmpty()) {
                                showEmptyState(true);
                            } else {
                                showEmptyState(false);
                                // Convert PartnerResponse to Hotel model for adapter
                                List<Hotel> hotels = convertPartnersToHotels(partners);
                                hotelList.clear();
                                hotelList.addAll(hotels);
                                hotelAdapter.updateData(hotelList);
                            }
                        } else {
                            Log.e(TAG, "Failed to load hotels: " + response.code());
                            Toast.makeText(HotelListActivity.this,
                                    "Không thể tải danh sách khách sạn", Toast.LENGTH_SHORT).show();
                            // Fallback to mock data
                            loadMockData();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<PartnerResponse>> call, Throwable t) {
                        showLoading(false);
                        Log.e(TAG, "API call failed: " + t.getMessage(), t);
                        Toast.makeText(HotelListActivity.this,
                                "Lỗi kết nối. Đang tải dữ liệu mẫu...", Toast.LENGTH_SHORT).show();
                        // Fallback to mock data
                        loadMockData();
                    }
                });
    }

    /**
     * Convert PartnerResponse list to Hotel model list
     */
    private List<Hotel> convertPartnersToHotels(List<PartnerResponse> partners) {
        List<Hotel> hotels = new ArrayList<>();

        Log.d(TAG, "Converting " + partners.size() + " partners to hotels");

        for (PartnerResponse partner : partners) {
            // Get primary image URL from partner
            String mainImageUrl = partner.getPrimaryImageUrl();

            // Debug logging
            Log.d(TAG, "Partner: " + partner.getPartnerName());
            Log.d(TAG, "  Primary Image URL: " + (mainImageUrl != null ? mainImageUrl : "NULL"));

            if (mainImageUrl == null) {
                mainImageUrl = ""; // Default empty if no image
            }

            // Format pricing from backend
            String originalPrice = "";
            String currentPrice = "Liên hệ";
            String priceDetails = "";
            int roomsAvailable = 0;

            if (partner.getBasePrice() != null && partner.getDiscountedPrice() != null) {
                // Format: "1,200,000 VND"
                java.text.NumberFormat vndFormat = java.text.NumberFormat
                        .getInstance(java.util.Locale.forLanguageTag("vi"));
                originalPrice = vndFormat.format(partner.getBasePrice()) + " VND";
                currentPrice = vndFormat.format(partner.getDiscountedPrice()) + " VND";

                if (partner.getTotalPriceWithTax() != null) {
                    priceDetails = "Tổng " + vndFormat.format(partner.getTotalPriceWithTax())
                            + " VND bao gồm thuế và phí";
                }

                if (partner.getAvailableRooms() != null) {
                    roomsAvailable = partner.getAvailableRooms();
                }

                Log.d(TAG, "  Base Price: " + originalPrice);
                Log.d(TAG, "  Discounted Price: " + currentPrice);
                Log.d(TAG, "  Total with Tax: " + priceDetails);
                Log.d(TAG, "  Available Rooms: " + roomsAvailable);
            }

            Hotel hotel = new Hotel(
                    partner.getPartnerName(),
                    partner.getFullAddress() != null ? partner.getFullAddress() : partner.getLocation(),
                    "Khách sạn", // Default property type
                    partner.getRating() != null ? partner.getRating().floatValue() : 0f, // Rating from API
                    partner.getReviewCount() != null ? partner.getReviewCount().intValue() : 0, // Reviews count from
                                                                                                // API
                    3, // Default star rating (will be updated or unused if item card uses rating)
                    mainImageUrl, // Main image URL from API
                    new ArrayList<>(), // Thumbnail URLs
                    true, // Has breakfast - default
                    true, // No pre-payment - default
                    "", // Deal text
                    0, // Xu points
                    originalPrice, // Original price from backend
                    currentPrice, // Discounted price from backend
                    priceDetails, // Total with tax
                    roomsAvailable, // Available rooms from backend
                    new ArrayList<>() // Amenities
            );

            // Store partner ID for later use (e.g., when navigating to room list)
            hotel.setPartnerId(partner.getPartnerId());

            hotels.add(hotel);
        }

        Log.d(TAG, "Converted to " + hotels.size() + " hotel items");
        return hotels;
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        rvHotels.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    private void showEmptyState(boolean show) {
        if (tvEmptyState != null) {
            tvEmptyState.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        rvHotels.setVisibility(show ? View.GONE : View.VISIBLE);
    }

    /**
     * Fallback mock data when API fails
     */
    private void loadMockData() {
        List<Hotel> mockHotels = new ArrayList<>();

        mockHotels.add(new Hotel(
                "Anh Trang Villa Dalat",
                "Phường 2, Đà Lạt",
                "Biệt thự",
                7.4f, 77, 2,
                "", Arrays.asList("", ""),
                true, true,
                "StayNOW Deal! Tiết kiệm 19.684 VND",
                596, "164.502 VND", "147.460 VND",
                "Tổng giá 170.316 VND\nbao gồm thuế và phí",
                4, Arrays.asList("Các tiện nghi ngoài trời", "Sân thượng/Sân hiên")));

        mockHotels.add(new Hotel(
                "Khách sạn Tala Dalat",
                "Phường 3, Đà Lạt",
                "Khách sạn",
                8.8f, 66, 4,
                "", Arrays.asList("", ""),
                true, true,
                "StayNOW Deal! Tiết kiệm 25.000 VND",
                750, "200.000 VND", "175.000 VND",
                "Tổng giá 200.000 VND\nbao gồm thuế và phí",
                3, Arrays.asList("Bàn Đồ", "Đã lưu")));

        mockHotels.add(new Hotel(
                "Sunset Dalat Villa",
                "Phường 1, Đà Lạt",
                "Biệt thự",
                8.2f, 45, 3,
                "", Arrays.asList("", ""),
                true, false, "",
                420, "180.000 VND", "160.000 VND",
                "Tổng giá 185.000 VND\nbao gồm thuế và phí",
                0, Arrays.asList("Wifi miễn phí", "Bãi đậu xe")));

        hotelList.addAll(mockHotels);
        hotelAdapter.updateData(hotelList);
    }

    private void showPriceDisplayOptions() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View bottomSheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_price_display, null);
        bottomSheetDialog.setContentView(bottomSheetView);

        View optionExcludeTax = bottomSheetView.findViewById(R.id.option_exclude_tax);
        View optionIncludeTax = bottomSheetView.findViewById(R.id.option_include_tax);
        ImageView checkExcludeTax = bottomSheetView.findViewById(R.id.check_exclude_tax);
        ImageView checkIncludeTax = bottomSheetView.findViewById(R.id.check_include_tax);
        ImageView btnClose = bottomSheetView.findViewById(R.id.btn_close);

        checkExcludeTax.setVisibility(isIncludingTax ? View.GONE : View.VISIBLE);
        checkIncludeTax.setVisibility(isIncludingTax ? View.VISIBLE : View.GONE);

        optionExcludeTax.setOnClickListener(v -> {
            isIncludingTax = false;
            checkExcludeTax.setVisibility(View.VISIBLE);
            checkIncludeTax.setVisibility(View.GONE);
            Toast.makeText(this, "Hiển thị giá chưa bao gồm thuế và phí", Toast.LENGTH_SHORT).show();
            bottomSheetDialog.dismiss();
        });

        optionIncludeTax.setOnClickListener(v -> {
            isIncludingTax = true;
            checkExcludeTax.setVisibility(View.GONE);
            checkIncludeTax.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Hiển thị giá bao gồm thuế và phí", Toast.LENGTH_SHORT).show();
            bottomSheetDialog.dismiss();
        });

        btnClose.setOnClickListener(v -> bottomSheetDialog.dismiss());
        bottomSheetDialog.show();
    }

    private void showSearchFilterOptions() {
        dimOverlay.setVisibility(View.VISIBLE);
        searchFilterOverlay.setVisibility(View.VISIBLE);

        // Initialize temp variables
        tempSearchLocationText = searchLocationText;
        tempSearchProvince = searchProvince;
        tempSearchDistrict = searchDistrict;
        tempSearchCheckInDate = searchCheckInDate;
        tempSearchCheckOutDate = searchCheckOutDate;
        tempSearchNights = searchNights;
        tempSearchRoomCount = searchRoomCount;
        tempSearchAdultCount = searchAdultCount;
        tempSearchChildCount = searchChildCount;

        ImageView btnCloseSearch = searchFilterOverlay.findViewById(R.id.btn_close_search);
        View btnSearch = searchFilterOverlay.findViewById(R.id.btn_search);

        // Find search_item views
        View searchItemDestination = searchFilterOverlay.findViewById(R.id.search_item_destination);
        TextView labelDestination = searchItemDestination.findViewById(R.id.label);
        TextView valueDestination = searchItemDestination.findViewById(R.id.value);
        TextView additionalInfoDestination = searchItemDestination.findViewById(R.id.additional_info);
        labelDestination.setText("Điểm đến");
        valueDestination.setText(searchLocationText);
        // Display real hotel count
        additionalInfoDestination
                .setText(String.format(java.util.Locale.forLanguageTag("vi"), "(%d khách sạn)", totalHotelCount));
        additionalInfoDestination.setVisibility(View.VISIBLE);

        View searchItemDates = searchFilterOverlay.findViewById(R.id.search_item_dates);
        TextView labelDates = searchItemDates.findViewById(R.id.label);
        TextView valueDates = searchItemDates.findViewById(R.id.value);
        TextView additionalInfoDates = searchItemDates.findViewById(R.id.additional_info);
        labelDates.setText("Ngày nhận - trả phòng");
        // Display real search dates
        String dateRange = searchCheckInDate + " - " + searchCheckOutDate;
        valueDates.setText(dateRange);
        additionalInfoDates.setText(String.format(java.util.Locale.forLanguageTag("vi"), "(%d đêm)", searchNights));
        additionalInfoDates.setVisibility(View.VISIBLE);

        View searchItemGuests = searchFilterOverlay.findViewById(R.id.search_item_guests);
        TextView labelGuests = searchItemGuests.findViewById(R.id.label);
        TextView valueGuests = searchItemGuests.findViewById(R.id.value);
        TextView additionalInfoGuests = searchItemGuests.findViewById(R.id.additional_info);
        labelGuests.setText("Số phòng & khách");
        // Display real guest counts
        String guestInfo = String.format(java.util.Locale.forLanguageTag("vi"),
                "%d Phòng, %d Người lớn", tempSearchRoomCount, tempSearchAdultCount);
        if (tempSearchChildCount > 0) {
            guestInfo += String.format(java.util.Locale.forLanguageTag("vi"), ", %d Trẻ em", tempSearchChildCount);
        }
        valueGuests.setText(guestInfo);
        additionalInfoGuests.setVisibility(View.GONE);

        btnCloseSearch.setOnClickListener(v -> hideSearchFilterOptions());
        dimOverlay.setOnClickListener(v -> hideSearchFilterOptions());

        searchItemDestination.setOnClickListener(v -> {
            showAddressPopup(valueDestination);
        });

        searchItemDates.setOnClickListener(v -> {
            showDatePicker(valueDates, additionalInfoDates);
        });

        searchItemGuests.setOnClickListener(v -> {
            showGuestPopup(valueGuests);
        });

        btnSearch.setOnClickListener(v -> {
            // Apply changes
            searchLocationText = tempSearchLocationText;
            searchProvince = tempSearchProvince;
            searchDistrict = tempSearchDistrict;
            searchCheckInDate = tempSearchCheckInDate;
            searchCheckOutDate = tempSearchCheckOutDate;
            searchNights = tempSearchNights;
            searchRoomCount = tempSearchRoomCount;
            searchAdultCount = tempSearchAdultCount;
            searchChildCount = tempSearchChildCount;

            Toast.makeText(this, "Đang tìm kiếm...", Toast.LENGTH_SHORT).show();
            hideSearchFilterOptions();
            loadHotelsFromApi(searchProvince, searchDistrict); // Reload hotels
        });
    }

    private void hideSearchFilterOptions() {
        dimOverlay.setVisibility(View.GONE);
        searchFilterOverlay.setVisibility(View.GONE);
    }

    private void showSortOptions() {
        dimOverlay.setVisibility(View.VISIBLE);
        sortOptionsOverlay.setVisibility(View.VISIBLE);

        ImageView btnClosSort = sortOptionsOverlay.findViewById(R.id.btn_close_sort);
        View sortOptionPopular = sortOptionsOverlay.findViewById(R.id.sort_option_popular);
        View sortOptionPriceLow = sortOptionsOverlay.findViewById(R.id.sort_option_price_low);
        View sortOptionPriceHigh = sortOptionsOverlay.findViewById(R.id.sort_option_price_high);
        View sortOptionRating = sortOptionsOverlay.findViewById(R.id.sort_option_rating);

        ImageView checkPopular = sortOptionsOverlay.findViewById(R.id.check_popular);
        ImageView checkPriceLow = sortOptionsOverlay.findViewById(R.id.check_price_low);
        ImageView checkPriceHigh = sortOptionsOverlay.findViewById(R.id.check_price_high);
        ImageView checkRating = sortOptionsOverlay.findViewById(R.id.check_rating);

        updateSortCheckMarks(checkPopular, checkPriceLow, checkPriceHigh, checkRating);

        btnClosSort.setOnClickListener(v -> hideSortOptions());
        dimOverlay.setOnClickListener(v -> hideSortOptions());

        sortOptionPopular.setOnClickListener(v -> {
            currentSortOption = "popular";
            updateSortCheckMarks(checkPopular, checkPriceLow, checkPriceHigh, checkRating);
            Toast.makeText(this, "Sắp xếp: Phổ biến nhất", Toast.LENGTH_SHORT).show();
            hideSortOptions();
        });

        sortOptionPriceLow.setOnClickListener(v -> {
            currentSortOption = "price_low";
            updateSortCheckMarks(checkPopular, checkPriceLow, checkPriceHigh, checkRating);
            Toast.makeText(this, "Sắp xếp: Giá thấp nhất", Toast.LENGTH_SHORT).show();
            hideSortOptions();
        });

        sortOptionPriceHigh.setOnClickListener(v -> {
            currentSortOption = "price_high";
            updateSortCheckMarks(checkPopular, checkPriceLow, checkPriceHigh, checkRating);
            Toast.makeText(this, "Sắp xếp: Giá cao nhất", Toast.LENGTH_SHORT).show();
            hideSortOptions();
        });

        sortOptionRating.setOnClickListener(v -> {
            currentSortOption = "rating";
            updateSortCheckMarks(checkPopular, checkPriceLow, checkPriceHigh, checkRating);
            Toast.makeText(this, "Sắp xếp: Xếp hạng cao nhất", Toast.LENGTH_SHORT).show();
            hideSortOptions();
        });
    }

    private void updateSortCheckMarks(ImageView checkPopular, ImageView checkPriceLow,
            ImageView checkPriceHigh, ImageView checkRating) {
        checkPopular.setVisibility(View.GONE);
        checkPriceLow.setVisibility(View.GONE);
        checkPriceHigh.setVisibility(View.GONE);
        checkRating.setVisibility(View.GONE);

        switch (currentSortOption) {
            case "popular":
                checkPopular.setVisibility(View.VISIBLE);
                break;
            case "price_low":
                checkPriceLow.setVisibility(View.VISIBLE);
                break;
            case "price_high":
                checkPriceHigh.setVisibility(View.VISIBLE);
                break;
            case "rating":
                checkRating.setVisibility(View.VISIBLE);
                break;
        }
    }

    private void hideSortOptions() {
        dimOverlay.setVisibility(View.GONE);
        sortOptionsOverlay.setVisibility(View.GONE);
    }

    private void showFilterOptions() {
        dimOverlay.setVisibility(View.VISIBLE);
        filterOptionsOverlay.setVisibility(View.VISIBLE);

        android.util.DisplayMetrics displayMetrics = new android.util.DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenHeight = displayMetrics.heightPixels;
        int bottomSheetHeight = (int) (screenHeight * 0.75);

        android.view.ViewGroup.LayoutParams params = filterOptionsOverlay.getLayoutParams();
        params.height = bottomSheetHeight;
        filterOptionsOverlay.setLayoutParams(params);

        android.view.animation.Animation slideUp = android.view.animation.AnimationUtils.loadAnimation(this,
                R.anim.slide_up);
        filterOptionsOverlay.startAnimation(slideUp);

        View btnCloseFilter = filterOptionsOverlay.findViewById(R.id.btn_close_filter);
        btnCloseFilter.setOnClickListener(v -> hideFilterOptions());

        dimOverlay.setOnClickListener(v -> hideFilterOptions());

        View btnClearFilter = filterOptionsOverlay.findViewById(R.id.btn_clear_filter);
        btnClearFilter.setOnClickListener(v -> {
            Toast.makeText(this, "Đã xóa bộ lọc", Toast.LENGTH_SHORT).show();
        });

        View btnShowResults = filterOptionsOverlay.findViewById(R.id.btn_show_results);
        btnShowResults.setOnClickListener(v -> {
            Toast.makeText(this, "Đang áp dụng bộ lọc...", Toast.LENGTH_SHORT).show();
            hideFilterOptions();
            loadHotelsFromApi(null, null);
        });

        setupPriceRangeSlider();
    }

    private void setupPriceRangeSlider() {
        com.google.android.material.slider.RangeSlider priceRangeSlider = filterOptionsOverlay
                .findViewById(R.id.price_range_slider);
        TextView tvPriceMin = filterOptionsOverlay.findViewById(R.id.tv_price_min);
        TextView tvPriceMax = filterOptionsOverlay.findViewById(R.id.tv_price_max);
        TextView btnResetPrice = filterOptionsOverlay.findViewById(R.id.btn_reset_price);

        java.text.NumberFormat currencyFormat = java.text.NumberFormat.getInstance(new java.util.Locale("vi", "VN"));

        priceRangeSlider.addOnChangeListener((slider, value, fromUser) -> {
            java.util.List<Float> values = slider.getValues();
            if (values.size() >= 2) {
                float minPrice = values.get(0);
                float maxPrice = values.get(1);

                tvPriceMin.setText("VND " + currencyFormat.format((long) minPrice));
                tvPriceMax.setText("VND " + currencyFormat.format((long) maxPrice));
            }
        });

        btnResetPrice.setOnClickListener(v -> {
            priceRangeSlider.setValues(0f, 24000000f);
            tvPriceMin.setText("VND 0");
            tvPriceMax.setText("VND " + currencyFormat.format(24000000L));
            Toast.makeText(this, "Đã đặt lại khoảng giá", Toast.LENGTH_SHORT).show();
        });
    }

    private void hideFilterOptions() {
        android.view.animation.Animation slideDown = android.view.animation.AnimationUtils.loadAnimation(this,
                R.anim.slide_down);
        slideDown.setAnimationListener(new android.view.animation.Animation.AnimationListener() {
            @Override
            public void onAnimationStart(android.view.animation.Animation animation) {
            }

            @Override
            public void onAnimationEnd(android.view.animation.Animation animation) {
                filterOptionsOverlay.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(android.view.animation.Animation animation) {
            }
        });
        filterOptionsOverlay.startAnimation(slideDown);
        dimOverlay.setVisibility(View.GONE);
    }

    @Override
    public void onHotelClick(Hotel hotel) {
        // Navigate to RoomListActivity with hotel/partner ID
        Intent intent = new Intent(this, RoomListActivity.class);
        intent.putExtra("HOTEL_ID", hotel.getPartnerId() != null ? String.valueOf(hotel.getPartnerId()) : "");
        intent.putExtra("HOTEL_NAME", hotel.getName());
        intent.putExtra("NIGHTS", searchNights);
        intent.putExtra("GUEST_COUNT", searchAdultCount);
        intent.putExtra("ROOM_COUNT", searchRoomCount);
        intent.putExtra("CHECK_IN_DATE", searchCheckInDate);
        intent.putExtra("CHECK_OUT_DATE", searchCheckOutDate);
        startActivity(intent);
    }

    @Override
    public void onSaveClick(Hotel hotel) {
        Toast.makeText(this, "Saved: " + hotel.getName(), Toast.LENGTH_SHORT).show();
    }

    private void showDatePicker(TextView tvDates, TextView tvNights) {
        com.google.android.material.datepicker.MaterialDatePicker.Builder<androidx.core.util.Pair<Long, Long>> builder = com.google.android.material.datepicker.MaterialDatePicker.Builder
                .dateRangePicker();
        builder.setTitleText("Chọn ngày");

        // Disable past dates
        com.google.android.material.datepicker.CalendarConstraints.Builder constraintsBuilder = new com.google.android.material.datepicker.CalendarConstraints.Builder();
        constraintsBuilder.setValidator(com.google.android.material.datepicker.DateValidatorPointForward.now());
        builder.setCalendarConstraints(constraintsBuilder.build());

        // If we have existing dates, selection could be set here
        // if (tempCheckInDateMillis != null && tempCheckOutDateMillis != null) {
        // builder.setSelection(new androidx.core.util.Pair<>(tempCheckInDateMillis,
        // tempCheckOutDateMillis));
        // }

        final com.google.android.material.datepicker.MaterialDatePicker<androidx.core.util.Pair<Long, Long>> picker = builder
                .build();

        picker.addOnPositiveButtonClickListener(selection -> {
            Long startDate = selection.first;
            Long endDate = selection.second;

            // Store for search
            tempCheckInDateMillis = startDate;
            tempCheckOutDateMillis = endDate;

            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("EEE, dd MMM yyyy",
                    new java.util.Locale("vi"));
            // Update temp strings for API/Intent
            java.text.SimpleDateFormat apiSdf = new java.text.SimpleDateFormat("dd MMM yyyy",
                    new java.util.Locale("vi"));

            tempSearchCheckInDate = apiSdf.format(new java.util.Date(startDate));
            tempSearchCheckOutDate = apiSdf.format(new java.util.Date(endDate));

            long diff = endDate - startDate;
            tempSearchNights = (int) java.util.concurrent.TimeUnit.DAYS.convert(diff,
                    java.util.concurrent.TimeUnit.MILLISECONDS);

            String startDateString = sdf.format(new java.util.Date(startDate));
            String endDateString = sdf.format(new java.util.Date(endDate));

            // Update UI
            String dateRange = tempSearchCheckInDate + " - " + tempSearchCheckOutDate;
            tvDates.setText(dateRange);
            tvNights.setText(String.format(java.util.Locale.forLanguageTag("vi"), "(%d đêm)", tempSearchNights));
        });

        picker.show(getSupportFragmentManager(), picker.toString());
    }

    private void showAddressPopup(TextView tvDestination) {
        final BottomSheetDialog dialog = new BottomSheetDialog(this);
        View dialogView = getLayoutInflater().inflate(R.layout.popup_address, null);
        dialog.setContentView(dialogView);

        // Initial Dummy Data - Same as MainActivity
        final List<com.hotello.androidclient.data.model.Destination> popularDestinations = new ArrayList<>();
        popularDestinations.add(new com.hotello.androidclient.data.model.Destination("Đà Nẵng",
                "Thành phố Đà Nẵng, Việt Nam", "Vùng", "2124 chỗ ở"));
        popularDestinations.add(new com.hotello.androidclient.data.model.Destination("Đà Lạt",
                "Tỉnh Lâm Đồng, Lam Dong, Việt Nam", "Thành phố", "1678 chỗ ở"));
        popularDestinations.add(new com.hotello.androidclient.data.model.Destination("Thành phố Vũng Tàu",
                "Bà Rịa - Vũng Tàu, Thành phố Hồ Chí Minh, Vi...", "Thành phố", "938 chỗ ở"));
        popularDestinations.add(new com.hotello.androidclient.data.model.Destination("Nha Trang",
                "Khánh Hòa, Tỉnh Khánh Hòa, Việt Nam", "Thành phố", "1264 chỗ ở"));
        popularDestinations
                .add(new com.hotello.androidclient.data.model.Destination("Bangkok", "Thái Lan", "Vùng", "5956 chỗ ở"));
        popularDestinations
                .add(new com.hotello.androidclient.data.model.Destination("Singapore", "", "Vùng", "1080 chỗ ở"));

        RecyclerView recyclerView = dialogView.findViewById(R.id.destinations_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        com.hotello.androidclient.ui.adapter.DestinationAdapter adapter = new com.hotello.androidclient.ui.adapter.DestinationAdapter(
                popularDestinations, destination -> {
                    // Update UI & Temp variables
                    tempSearchLocationText = destination.getName();
                    tvDestination.setText(tempSearchLocationText);

                    tempSearchProvince = destination.getName();
                    tempSearchDistrict = null;

                    dialog.dismiss();
                });
        recyclerView.setAdapter(adapter);

        // Add search functionality
        android.widget.EditText searchEditText = dialogView.findViewById(R.id.search_edit_text);
        final android.os.Handler searchHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable searchRunnable = new Runnable() {
            @Override
            public void run() {
                String query = searchEditText.getText().toString().trim();
                if (!query.isEmpty() && query.length() >= 2) {
                    apiService.getAddressSuggestions(query, 10).enqueue(
                            new retrofit2.Callback<List<com.hotello.androidclient.dto.goong.AddressSuggestion>>() {
                                @Override
                                public void onResponse(
                                        retrofit2.Call<List<com.hotello.androidclient.dto.goong.AddressSuggestion>> call,
                                        retrofit2.Response<List<com.hotello.androidclient.dto.goong.AddressSuggestion>> response) {
                                    if (response.isSuccessful() && response.body() != null) {
                                        List<com.hotello.androidclient.data.model.Destination> suggestions = new ArrayList<>();
                                        for (com.hotello.androidclient.dto.goong.AddressSuggestion suggestion : response
                                                .body()) {
                                            String hotelCountText = "";
                                            if (suggestion.getHotelCount() != null && suggestion.getHotelCount() > 0) {
                                                hotelCountText = suggestion.getHotelCount() + " khách sạn";
                                            }
                                            suggestions.add(new com.hotello.androidclient.data.model.Destination(
                                                    suggestion.getMainText() != null ? suggestion.getMainText()
                                                            : suggestion.getDescription(),
                                                    suggestion.getSecondaryText() != null
                                                            ? suggestion.getSecondaryText()
                                                            : "",
                                                    "Địa chỉ",
                                                    hotelCountText));
                                        }
                                        adapter.updateDestinations(suggestions);
                                    } else {
                                        filterLocalDestinations(query, adapter, popularDestinations);
                                    }
                                }

                                @Override
                                public void onFailure(
                                        retrofit2.Call<List<com.hotello.androidclient.dto.goong.AddressSuggestion>> call,
                                        Throwable t) {
                                    filterLocalDestinations(query, adapter, popularDestinations);
                                }
                            });
                } else if (query.isEmpty()) {
                    adapter.updateDestinations(popularDestinations);
                }
            }
        };

        searchEditText.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchHandler.removeCallbacks(searchRunnable);
                searchHandler.postDelayed(searchRunnable, 500);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        View closeButton = dialogView.findViewById(R.id.close_button);
        if (closeButton != null) {
            closeButton.setOnClickListener(view -> dialog.dismiss());
        }
        dialog.show();
    }

    private void filterLocalDestinations(String query, com.hotello.androidclient.ui.adapter.DestinationAdapter adapter,
            List<com.hotello.androidclient.data.model.Destination> popularDestinations) {
        List<com.hotello.androidclient.data.model.Destination> filtered = new ArrayList<>();
        for (com.hotello.androidclient.data.model.Destination dest : popularDestinations) {
            if (dest.getName().toLowerCase().contains(query.toLowerCase()) ||
                    dest.getSubName().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(dest);
            }
        }
        adapter.updateDestinations(filtered);
    }

    private void showGuestPopup(TextView tvGuests) {
        final BottomSheetDialog dialog = new BottomSheetDialog(this);
        View dialogView = getLayoutInflater().inflate(R.layout.popup_room_quantity, null);
        dialog.setContentView(dialogView);

        final int[] tempRoom = { tempSearchRoomCount };
        final int[] tempAdult = { tempSearchAdultCount };
        final int[] tempChild = { tempSearchChildCount };

        TextView roomCountText = dialogView.findViewById(R.id.room_count_text);
        TextView adultCountText = dialogView.findViewById(R.id.adult_count_text);
        TextView childCountText = dialogView.findViewById(R.id.child_count_text);

        roomCountText.setText(String.valueOf(tempRoom[0]));
        adultCountText.setText(String.valueOf(tempAdult[0]));
        childCountText.setText(String.valueOf(tempChild[0]));

        // Setup click listeners (similar to MainActivity)
        dialogView.findViewById(R.id.room_minus_button).setOnClickListener(v -> {
            if (tempRoom[0] > 1) {
                tempRoom[0]--;
                roomCountText.setText(String.valueOf(tempRoom[0]));
            }
        });
        dialogView.findViewById(R.id.room_plus_button).setOnClickListener(v -> {
            tempRoom[0]++;
            roomCountText.setText(String.valueOf(tempRoom[0]));
        });
        dialogView.findViewById(R.id.adult_minus_button).setOnClickListener(v -> {
            if (tempAdult[0] > 1) {
                tempAdult[0]--;
                adultCountText.setText(String.valueOf(tempAdult[0]));
            }
        });
        dialogView.findViewById(R.id.adult_plus_button).setOnClickListener(v -> {
            tempAdult[0]++;
            adultCountText.setText(String.valueOf(tempAdult[0]));
        });
        dialogView.findViewById(R.id.child_minus_button).setOnClickListener(v -> {
            if (tempChild[0] > 0) {
                tempChild[0]--;
                childCountText.setText(String.valueOf(tempChild[0]));
            }
        });
        dialogView.findViewById(R.id.child_plus_button).setOnClickListener(v -> {
            tempChild[0]++;
            childCountText.setText(String.valueOf(tempChild[0]));
        });

        dialogView.findViewById(R.id.choose_button).setOnClickListener(v -> {
            tempSearchRoomCount = tempRoom[0];
            tempSearchAdultCount = tempAdult[0];
            tempSearchChildCount = tempChild[0];

            String guestInfo = String.format(java.util.Locale.forLanguageTag("vi"),
                    "%d Phòng, %d Người lớn", tempSearchRoomCount, tempSearchAdultCount);
            if (tempSearchChildCount > 0) {
                guestInfo += String.format(java.util.Locale.forLanguageTag("vi"), ", %d Trẻ em", tempSearchChildCount);
            }
            tvGuests.setText(guestInfo);

            dialog.dismiss();
        });

        View closeButton = dialogView.findViewById(R.id.close_button);
        if (closeButton != null) {
            closeButton.setOnClickListener(view -> dialog.dismiss());
        }

        dialog.show();
    }
}
