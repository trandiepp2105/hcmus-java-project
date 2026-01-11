package com.hotello.androidclient.ui.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hotello.androidclient.R;
import com.hotello.androidclient.network.ApiClient;
import com.hotello.androidclient.network.ApiService;
import com.hotello.androidclient.dto.review.ReviewStatisticsResponse;
import com.hotello.androidclient.ui.adapter.ReviewAdapter;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity to display full review list with statistics and pagination
 */
public class ReviewActivity extends AppCompatActivity {

    private static final String TAG = "ReviewActivity";
    private static final int PAGE_SIZE = 30;

    private Integer partnerId;
    private String hotelName;
    private int currentPage = 0;
    private boolean isLoading = false;
    private boolean hasMoreData = true;

    // Views
    private ImageView btnBack;
    private TextView tvOverallRating;
    private TextView tvTotalReviews;
    private TextView tvValueCleanliness;
    private TextView tvValueRoomComfort;
    private TextView tvValueFood;
    private TextView tvValueLocation;
    private TextView tvValueService;
    private RecyclerView rvReviews;
    private ProgressBar progressLoading;
    private LinearLayout popularMentionsFlex;

    private ApiService apiService;
    private ReviewAdapter reviewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);

        // Get intent extras
        partnerId = getIntent().getIntExtra("PARTNER_ID", 0);
        hotelName = getIntent().getStringExtra("HOTEL_NAME");

        apiService = ApiClient.getInstance().getApiService();

        initViews();
        setupListeners();
        loadStatistics();
        loadReviews();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        tvOverallRating = findViewById(R.id.tv_overall_rating);
        tvTotalReviews = findViewById(R.id.tv_total_reviews);
        tvValueCleanliness = findViewById(R.id.value_cleanliness);
        tvValueRoomComfort = findViewById(R.id.value_room_comfort);
        tvValueFood = findViewById(R.id.value_food);
        tvValueLocation = findViewById(R.id.value_location);
        tvValueService = findViewById(R.id.value_service);
        rvReviews = findViewById(R.id.rv_reviews);
        progressLoading = findViewById(R.id.progress_loading);

        // Setup RecyclerView
        reviewAdapter = new ReviewAdapter(this);
        rvReviews.setLayoutManager(new LinearLayoutManager(this));
        rvReviews.setAdapter(reviewAdapter);

        // Setup scroll listener for pagination
        rvReviews.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null) {
                    int visibleItemCount = layoutManager.getChildCount();
                    int totalItemCount = layoutManager.getItemCount();
                    int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();

                    if (!isLoading && hasMoreData) {
                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 5
                                && firstVisibleItemPosition >= 0) {
                            loadMoreReviews();
                        }
                    }
                }
            }
        });
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadStatistics() {
        Log.d(TAG, "Loading statistics for partner: " + partnerId);

        apiService.getReviewStatistics(partnerId)
                .enqueue(new Callback<ReviewStatisticsResponse>() {
                    @Override
                    public void onResponse(Call<ReviewStatisticsResponse> call,
                            Response<ReviewStatisticsResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            displayStatistics(response.body());
                        } else {
                            Log.e(TAG, "Failed to load statistics: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<ReviewStatisticsResponse> call, Throwable t) {
                        Log.e(TAG, "API call failed", t);
                    }
                });
    }

    private void displayStatistics(ReviewStatisticsResponse stats) {
        // Overall rating
        tvOverallRating.setText(String.format("%.1f", stats.getOverallRating()));
        tvTotalReviews.setText("(" + stats.getTotalReviews() + " đánh giá)");

        // Category averages
        Map<String, Double> categoryAverages = stats.getCategoryAverages();
        if (categoryAverages != null) {
            if (categoryAverages.containsKey("Vệ sinh")) {
                tvValueCleanliness.setText(String.format("%.1f", categoryAverages.get("Vệ sinh")));
            }
            if (categoryAverages.containsKey("Tiện nghi phòng")) {
                tvValueRoomComfort.setText(String.format("%.1f", categoryAverages.get("Tiện nghi phòng")));
            }
            if (categoryAverages.containsKey("Đồ ăn")) {
                tvValueFood.setText(String.format("%.1f", categoryAverages.get("Đồ ăn")));
            }
            if (categoryAverages.containsKey("Vị trí")) {
                tvValueLocation.setText(String.format("%.1f", categoryAverages.get("Vị trí")));
            }
            if (categoryAverages.containsKey("Dịch vụ & Tiện ích")) {
                tvValueService.setText(String.format("%.1f", categoryAverages.get("Dịch vụ & Tiện ích")));
            }
        }
    }

    private void loadReviews() {
        loadReviewsPage(0);
    }

    private void loadMoreReviews() {
        currentPage++;
        loadReviewsPage(currentPage);
    }

    private void loadReviewsPage(int page) {
        if (isLoading)
            return;
        isLoading = true;
        progressLoading.setVisibility(View.VISIBLE);

        Log.d(TAG, "Loading reviews page " + page + " for partner: " + partnerId);

        apiService.getReviewsPaginated(partnerId, page, PAGE_SIZE)
                .enqueue(
                        new Callback<com.hotello.androidclient.dto.review.PageResponse<com.hotello.androidclient.dto.review.ReviewResponse>>() {
                            @Override
                            public void onResponse(
                                    Call<com.hotello.androidclient.dto.review.PageResponse<com.hotello.androidclient.dto.review.ReviewResponse>> call,
                                    Response<com.hotello.androidclient.dto.review.PageResponse<com.hotello.androidclient.dto.review.ReviewResponse>> response) {
                                isLoading = false;
                                progressLoading.setVisibility(View.GONE);

                                if (response.isSuccessful() && response.body() != null) {
                                    com.hotello.androidclient.dto.review.PageResponse<com.hotello.androidclient.dto.review.ReviewResponse> pageResponse = response
                                            .body();
                                    List<com.hotello.androidclient.dto.review.ReviewResponse> reviews = pageResponse
                                            .getContent();

                                    if (page == 0) {
                                        reviewAdapter.setReviews(reviews);
                                    } else {
                                        reviewAdapter.addReviews(reviews);
                                    }

                                    hasMoreData = !pageResponse.isLast();
                                    Log.d(TAG, "Loaded " + reviews.size() + " reviews, hasMore: " + hasMoreData);
                                } else {
                                    Log.e(TAG, "Failed to load reviews: " + response.code());
                                }
                            }

                            @Override
                            public void onFailure(
                                    Call<com.hotello.androidclient.dto.review.PageResponse<com.hotello.androidclient.dto.review.ReviewResponse>> call,
                                    Throwable t) {
                                isLoading = false;
                                progressLoading.setVisibility(View.GONE);
                                Log.e(TAG, "API call failed", t);
                            }
                        });
    }
}
