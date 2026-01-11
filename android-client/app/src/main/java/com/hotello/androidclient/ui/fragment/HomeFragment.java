package com.hotello.androidclient.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.util.Pair;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.hotello.androidclient.R;
import com.hotello.androidclient.data.model.Destination;
import com.hotello.androidclient.data.model.RecentSearchLocation;
import com.hotello.androidclient.data.model.RecentlyViewedHotel;
import com.hotello.androidclient.dto.goong.AddressSuggestion;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.ui.activity.HotelListActivity;
import com.hotello.androidclient.ui.activity.RoomListActivity;
import com.hotello.androidclient.ui.adapter.DestinationAdapter;
import com.hotello.androidclient.ui.adapter.RecentlyViewedAdapter;
import com.hotello.androidclient.utils.RecentSearchLocationManager;
import com.hotello.androidclient.utils.RecentlyViewedManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class HomeFragment extends Fragment {

    private TextView dateText;
    private TextView dateNightsText;
    private TextView guestText;
    private TextView locationText;

    private int roomCount = 1;
    private int adultCount = 2;
    private int childCount = 0;

    // Search parameters
    private String selectedProvince = null;
    private String selectedDistrict = null;
    private String selectedLocationText = "Gần tôi";
    private Long checkInDateMillis = null;
    private Long checkOutDateMillis = null;
    private int nights = 1;

    // Recently Viewed
    private RecentlyViewedManager recentlyViewedManager;
    private RecentlyViewedAdapter recentlyViewedAdapter;
    private View recentlyViewedTitle;
    private RecyclerView rvRecentlyViewed;

    // Recent Search Locations
    private RecentSearchLocationManager recentSearchLocationManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dateText = view.findViewById(R.id.date_text);
        dateNightsText = view.findViewById(R.id.date_nights_text);
        guestText = view.findViewById(R.id.guest_text);
        locationText = view.findViewById(R.id.location_text);

        // Set default dates to today and tomorrow
        initializeDefaultDates();

        View dateContainer = view.findViewById(R.id.date_container);
        View locationContainer = view.findViewById(R.id.location_container);
        View guestContainer = view.findViewById(R.id.guest_container);

        dateContainer.setOnClickListener(v -> showDatePicker());
        locationContainer.setOnClickListener(v -> showAddressPopup());
        guestContainer.setOnClickListener(v -> showGuestPopup());

        // Search button click listener
        View searchButton = view.findViewById(R.id.search_button);
        searchButton.setOnClickListener(v -> performSearch());

        setupRecentlyViewed(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRecentlyViewed();
    }

    private void setupRecentlyViewed(View view) {
        recentlyViewedTitle = view.findViewById(R.id.recently_viewed_title);
        rvRecentlyViewed = view.findViewById(R.id.rv_recently_viewed);
        recentlyViewedManager = new RecentlyViewedManager(requireContext());

        recentlyViewedAdapter = new RecentlyViewedAdapter(requireContext(), new ArrayList<>(), hotel -> {
            // Navigate to RoomListActivity
            Intent intent = new Intent(requireContext(), RoomListActivity.class);
            intent.putExtra("HOTEL_ID", String.valueOf(hotel.getPartnerId()));
            intent.putExtra("HOTEL_NAME", hotel.getName());
            startActivity(intent);
        });

        rvRecentlyViewed.setAdapter(recentlyViewedAdapter);
        rvRecentlyViewed
                .setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
    }

    private void loadRecentlyViewed() {
        List<RecentlyViewedHotel> hotels = recentlyViewedManager.getRecentlyViewed();
        if (hotels != null && !hotels.isEmpty()) {
            recentlyViewedTitle.setVisibility(View.VISIBLE);
            rvRecentlyViewed.setVisibility(View.VISIBLE);
            recentlyViewedAdapter.updateData(hotels);
        } else {
            recentlyViewedTitle.setVisibility(View.GONE);
            rvRecentlyViewed.setVisibility(View.GONE);
        }
    }

    private void initializeDefaultDates() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy", new Locale("vi"));

        // Today
        Date today = new Date();
        String startDateString = sdf.format(today);

        // Tomorrow
        Date tomorrow = new Date(today.getTime() + TimeUnit.DAYS.toMillis(1));
        String endDateString = sdf.format(tomorrow);

        dateText.setText(String.format("%s - %s", startDateString, endDateString));
        dateNightsText.setText("1 đêm");
    }

    private void showDatePicker() {
        MaterialDatePicker.Builder<Pair<Long, Long>> builder = MaterialDatePicker.Builder.dateRangePicker();
        builder.setTitleText("Chọn ngày");

        // Disable past dates
        CalendarConstraints.Builder constraintsBuilder = new CalendarConstraints.Builder();
        constraintsBuilder.setValidator(DateValidatorPointForward.now());
        builder.setCalendarConstraints(constraintsBuilder.build());

        final MaterialDatePicker<Pair<Long, Long>> picker = builder.build();

        picker.addOnPositiveButtonClickListener(selection -> {
            Long startDate = selection.first;
            Long endDate = selection.second;

            // Store for search
            checkInDateMillis = startDate;
            checkOutDateMillis = endDate;

            SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy", new Locale("vi"));
            String startDateString = sdf.format(new Date(startDate));
            String endDateString = sdf.format(new Date(endDate));

            long diff = endDate - startDate;
            nights = (int) TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);

            dateText.setText(String.format("%s - %s", startDateString, endDateString));
            dateNightsText.setText(String.format(new Locale("vi"), "%d đêm", nights));
        });

        picker.show(getParentFragmentManager(), picker.toString());
    }

    private void showAddressPopup() {
        final BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.popup_address,
                (ViewGroup) requireActivity().findViewById(android.R.id.content), false);
        dialog.setContentView(dialogView);

        // Initialize manager if needed
        if (recentSearchLocationManager == null) {
            recentSearchLocationManager = new RecentSearchLocationManager(requireContext());
        }

        // Get recent search locations
        List<RecentSearchLocation> recentLocations = recentSearchLocationManager.getRecentLocations();

        // Prepare destinations list: recent searches + popular destinations
        final List<Destination> allDestinations = new ArrayList<>();

        // Add recent searches first (if any)
        if (!recentLocations.isEmpty()) {
            // Add a header for recent searches
            allDestinations.add(new Destination("🕒 Tìm kiếm gần đây", "", "Header", ""));
            for (RecentSearchLocation location : recentLocations) {
                allDestinations.add(new Destination(
                        location.getAddress(),
                        "",
                        "Gần đây",
                        ""));
            }
        }

        // Add popular destinations header and items
        final List<Destination> popularDestinations = new ArrayList<>();

        // Map to track AddressSuggestion data for each destination
        final java.util.Map<String, AddressSuggestion> suggestionMap = new java.util.HashMap<>();

        // Popular location search terms - will call API for each
        final String[] popularQueries = { "Quận 1, Hồ Chí Minh", "Hà Nội", "Nha Trang", "Đà Lạt", "Đà Nẵng" };
        final java.util.concurrent.atomic.AtomicInteger loadedCount = new java.util.concurrent.atomic.AtomicInteger(0);

        // Add header for popular destinations
        allDestinations.add(new Destination("📍 Điểm đến phổ biến", "", "Header", ""));

        // Setup RecyclerView and adapter BEFORE API calls so adapter can be referenced
        RecyclerView recyclerView = dialogView.findViewById(R.id.destinations_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        final DestinationAdapter adapter = new DestinationAdapter(allDestinations, destination -> {
            // Update UI
            selectedLocationText = destination.getName();
            locationText.setText(selectedLocationText);

            // Extract province/district from AddressSuggestion if available
            AddressSuggestion suggestion = suggestionMap.get(destination.getName());
            if (suggestion != null) {
                selectedProvince = suggestion.getProvince();
                selectedDistrict = suggestion.getDistrict();
                Log.d("HomeFragment", "Selected - Province: " + selectedProvince + ", District: " + selectedDistrict);
            } else {
                selectedProvince = destination.getName();
                selectedDistrict = null;
                Log.d("HomeFragment", "Fallback - Using name as province: " + selectedProvince);
            }

            // Save to recent search locations (skip if it's a header)
            if (!"Header".equals(destination.getTag())) {
                RecentSearchLocation location = new RecentSearchLocation(
                        destination.getName(), 0.0, 0.0);
                recentSearchLocationManager.addLocation(location);
            }

            dialog.dismiss();
        });
        recyclerView.setAdapter(adapter);

        // Fetch each popular destination from API
        for (String query : popularQueries) {
            ApiClient.getInstance().getApiService()
                    .getAddressSuggestions(query, 1)
                    .enqueue(new retrofit2.Callback<List<AddressSuggestion>>() {
                        @Override
                        public void onResponse(retrofit2.Call<List<AddressSuggestion>> call,
                                retrofit2.Response<List<AddressSuggestion>> response) {
                            if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                                AddressSuggestion suggestion = response.body().get(0);
                                String hotelCountText = "";
                                if (suggestion.getHotelCount() != null && suggestion.getHotelCount() > 0) {
                                    hotelCountText = suggestion.getHotelCount() + " khách sạn";
                                }

                                String destName = suggestion.getMainText() != null
                                        ? suggestion.getMainText()
                                        : suggestion.getDescription();

                                Destination dest = new Destination(
                                        destName,
                                        suggestion.getSecondaryText() != null ? suggestion.getSecondaryText() : "",
                                        "Phổ biến",
                                        hotelCountText);

                                // Update UI immediately when each result arrives
                                if (getActivity() != null) {
                                    getActivity().runOnUiThread(() -> {
                                        allDestinations.add(dest);
                                        suggestionMap.put(destName, suggestion);
                                        adapter.notifyItemInserted(allDestinations.size() - 1);
                                    });
                                }
                            }
                            loadedCount.incrementAndGet();
                        }

                        @Override
                        public void onFailure(retrofit2.Call<List<AddressSuggestion>> call, Throwable t) {
                            Log.e("HomeFragment", "Failed to load popular destination: " + query);
                            loadedCount.incrementAndGet();
                        }
                    });
        }

        // Add search functionality with Goong API via backend
        EditText searchEditText = dialogView.findViewById(R.id.search_edit_text);
        final Handler searchHandler = new Handler(Looper.getMainLooper());
        final Runnable searchRunnable = new Runnable() {
            @Override
            public void run() {
                String query = searchEditText.getText().toString().trim();
                if (!query.isEmpty() && query.length() >= 2) {
                    // Call Goong API via backend
                    ApiClient.getInstance().getApiService()
                            .getAddressSuggestions(query, 10)
                            .enqueue(new retrofit2.Callback<List<AddressSuggestion>>() {
                                @Override
                                public void onResponse(retrofit2.Call<List<AddressSuggestion>> call,
                                        retrofit2.Response<List<AddressSuggestion>> response) {
                                    if (response.isSuccessful() && response.body() != null) {
                                        List<Destination> suggestions = new ArrayList<>();
                                        for (AddressSuggestion suggestion : response.body()) {
                                            String hotelCountText = "";
                                            if (suggestion.getHotelCount() != null && suggestion.getHotelCount() > 0) {
                                                hotelCountText = suggestion.getHotelCount() + " khách sạn";
                                            }
                                            suggestions.add(new Destination(
                                                    suggestion.getMainText() != null ? suggestion.getMainText()
                                                            : suggestion.getDescription(),
                                                    suggestion.getSecondaryText() != null
                                                            ? suggestion.getSecondaryText()
                                                            : "",
                                                    "Địa chỉ",
                                                    hotelCountText));

                                            // Store suggestion data for later use
                                            String destName = suggestion.getMainText() != null
                                                    ? suggestion.getMainText()
                                                    : suggestion.getDescription();
                                            suggestionMap.put(destName, suggestion);
                                        }
                                        adapter.updateDestinations(suggestions);
                                        Log.d("HomeFragment",
                                                "Found " + suggestions.size() + " suggestions for: " + query);
                                    } else {
                                        Log.e("HomeFragment", "API error: " + response.code());
                                        // Fallback to local filter
                                        filterLocalDestinations(query, adapter, popularDestinations);
                                    }
                                }

                                @Override
                                public void onFailure(retrofit2.Call<List<AddressSuggestion>> call, Throwable t) {
                                    Log.e("HomeFragment", "API call failed: " + t.getMessage());
                                    if (getContext() != null) {
                                        Toast.makeText(getContext(), "Không thể kết nối tới server",
                                                Toast.LENGTH_SHORT).show();
                                    }
                                    // Fallback to local filter
                                    filterLocalDestinations(query, adapter, popularDestinations);
                                }
                            });
                } else if (query.isEmpty()) {
                    adapter.updateDestinations(popularDestinations);
                }
            }
        };

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Cancel previous search and schedule new one (debounce)
                searchHandler.removeCallbacks(searchRunnable);
                searchHandler.postDelayed(searchRunnable, 500); // 500ms debounce
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        View closeButton = dialogView.findViewById(R.id.close_button);
        if (closeButton != null) {
            closeButton.setOnClickListener(view -> dialog.dismiss());
        }

        dialog.show();
    }

    // Helper method to filter local destinations
    private void filterLocalDestinations(String query, DestinationAdapter adapter,
            List<Destination> popularDestinations) {
        List<Destination> filtered = new ArrayList<>();
        for (Destination dest : popularDestinations) {
            if (dest.getName().toLowerCase().contains(query.toLowerCase()) ||
                    dest.getSubName().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(dest);
            }
        }
        adapter.updateDestinations(filtered);
    }

    private void showGuestPopup() {
        final BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.popup_room_quantity,
                (ViewGroup) requireActivity().findViewById(android.R.id.content), false);
        dialog.setContentView(dialogView);

        final int[] tempRoomCount = { roomCount };
        final int[] tempAdultCount = { adultCount };
        final int[] tempChildCount = { childCount };

        TextView roomCountText = dialogView.findViewById(R.id.room_count_text);
        TextView adultCountText = dialogView.findViewById(R.id.adult_count_text);
        TextView childCountText = dialogView.findViewById(R.id.child_count_text);

        roomCountText.setText(String.valueOf(tempRoomCount[0]));
        adultCountText.setText(String.valueOf(tempAdultCount[0]));
        childCountText.setText(String.valueOf(tempChildCount[0]));

        dialogView.findViewById(R.id.room_minus_button).setOnClickListener(v -> {
            if (tempRoomCount[0] > 1) {
                tempRoomCount[0]--;
                roomCountText.setText(String.valueOf(tempRoomCount[0]));
            }
        });
        dialogView.findViewById(R.id.room_plus_button).setOnClickListener(v -> {
            tempRoomCount[0]++;
            roomCountText.setText(String.valueOf(tempRoomCount[0]));
        });

        dialogView.findViewById(R.id.adult_minus_button).setOnClickListener(v -> {
            if (tempAdultCount[0] > 1) {
                tempAdultCount[0]--;
                adultCountText.setText(String.valueOf(tempAdultCount[0]));
            }
        });
        dialogView.findViewById(R.id.adult_plus_button).setOnClickListener(v -> {
            tempAdultCount[0]++;
            adultCountText.setText(String.valueOf(tempAdultCount[0]));
        });

        dialogView.findViewById(R.id.child_minus_button).setOnClickListener(v -> {
            if (tempChildCount[0] > 0) {
                tempChildCount[0]--;
                childCountText.setText(String.valueOf(tempChildCount[0]));
            }
        });
        dialogView.findViewById(R.id.child_plus_button).setOnClickListener(v -> {
            tempChildCount[0]++;
            childCountText.setText(String.valueOf(tempChildCount[0]));
        });

        dialogView.findViewById(R.id.choose_button).setOnClickListener(v -> {
            roomCount = tempRoomCount[0];
            adultCount = tempAdultCount[0];
            childCount = tempChildCount[0];
            guestText.setText(String.format(Locale.forLanguageTag("vi"), "%d Phòng, %d Người lớn, %d Trẻ em", roomCount,
                    adultCount, childCount));
            dialog.dismiss();
        });

        View closeButton = dialogView.findViewById(R.id.close_button);
        if (closeButton != null) {
            closeButton.setOnClickListener(view -> dialog.dismiss());
        }

        dialog.show();
    }

    /**
     * Perform hotel search and navigate to HotelListActivity
     */
    private void performSearch() {
        Intent intent = new Intent(requireContext(), HotelListActivity.class);

        // Pass location search parameters
        if (selectedProvince != null) {
            intent.putExtra("SEARCH_PROVINCE", selectedProvince);
        }
        if (selectedDistrict != null) {
            intent.putExtra("SEARCH_DISTRICT", selectedDistrict);
        }
        intent.putExtra("SEARCH_LOCATION_TEXT", selectedLocationText);

        // Pass date information
        if (checkInDateMillis != null && checkOutDateMillis != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", new Locale("vi"));
            intent.putExtra("CHECK_IN_DATE", sdf.format(new Date(checkInDateMillis)));
            intent.putExtra("CHECK_OUT_DATE", sdf.format(new Date(checkOutDateMillis)));
            intent.putExtra("NIGHTS", nights);
        }

        // Pass guest info
        intent.putExtra("ROOM_COUNT", roomCount);
        intent.putExtra("ADULT_COUNT", adultCount);
        intent.putExtra("CHILD_COUNT", childCount);

        startActivity(intent);
    }
}
