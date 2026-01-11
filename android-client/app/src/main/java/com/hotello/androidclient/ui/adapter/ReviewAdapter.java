package com.hotello.androidclient.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.review.ReviewResponse;
import com.hotello.androidclient.utils.ImageLoader;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private Context context;
    private List<ReviewResponse> reviews;

    public ReviewAdapter(Context context) {
        this.context = context;
        this.reviews = new ArrayList<>();
    }

    public void setReviews(List<ReviewResponse> reviews) {
        this.reviews = reviews != null ? reviews : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * Add more reviews for pagination
     */
    public void addReviews(List<ReviewResponse> newReviews) {
        if (newReviews != null && !newReviews.isEmpty()) {
            int startPosition = this.reviews.size();
            this.reviews.addAll(newReviews);
            notifyItemRangeInserted(startPosition, newReviews.size());
        }
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        ReviewResponse review = reviews.get(position);
        holder.bind(review);
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    class ReviewViewHolder extends RecyclerView.ViewHolder {
        ImageView ivUserAvatar;
        TextView tvUserName;
        TextView tvRating;
        TextView tvComment;
        TextView tvDate;
        TextView tvStayInfo;
        TextView tvHelpfulCount;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            ivUserAvatar = itemView.findViewById(R.id.iv_user_avatar);
            tvUserName = itemView.findViewById(R.id.tv_user_name);
            tvRating = itemView.findViewById(R.id.tv_rating);
            tvComment = itemView.findViewById(R.id.tv_comment);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvStayInfo = itemView.findViewById(R.id.tv_stay_info);
            tvHelpfulCount = itemView.findViewById(R.id.tv_helpful_count);
        }

        public void bind(ReviewResponse review) {
            // User name
            String displayName = review.getUserName();
            if (review.getIsAnonymous() != null && review.getIsAnonymous()) {
                // Mask name if anonymous: "L***e"
                displayName = "Khách ẩn danh";
                if (review.getUserName() != null && review.getUserName().length() > 2) {
                    String original = review.getUserName();
                    displayName = original.charAt(0) + "***" + original.charAt(original.length() - 1);
                }
            } else if (displayName != null && displayName.length() > 2) {
                // Still mask for privacy as per image
                displayName = displayName.charAt(0) + "***" + displayName.charAt(displayName.length() - 1);
            }
            tvUserName.setText(displayName != null ? displayName : "Khách hàng");

            // Rating
            Double rating = review.getRating();
            if (rating != null) {
                tvRating.setText(String.format(Locale.getDefault(), "%.1f", rating));
            } else {
                tvRating.setText("N/A");
            }

            // Comment
            if (review.getComment() != null) {
                tvComment.setText(review.getComment());
            } else {
                tvComment.setText("");
            }

            // Stay Info
            if (review.getRoomTypeName() != null) {
                tvStayInfo.setText(review.getRoomTypeName());
            } else {
                tvStayInfo.setText("Kỳ nghỉ tiêu chuẩn");
            }

            // Date - format as "Đánh giá tháng MM yyyy"
            if (review.getCreatedAt() != null) {
                tvDate.setText(formatReviewDate(review.getCreatedAt()));
            } else {
                tvDate.setText("");
            }

            // Helpful count (Mock data for now as API doesn't have it)
            // Random number between 1 and 10
            int helpfulCount = (review.getId() != null ? review.getId() % 10 : 3) + 1;
            tvHelpfulCount.setText(helpfulCount + " người nghĩ đánh giá này hữu ích");

            // User avatar
            if (review.getUserAvatar() != null && !review.getUserAvatar().isEmpty()) {
                ImageLoader.loadImageFromUrl(context, ivUserAvatar, review.getUserAvatar());
            } else {
                ivUserAvatar.setImageResource(R.drawable.ic_person);
            }
        }

        private String formatReviewDate(String timestamp) {
            try {
                // Input format: "yyyy-MM-dd'T'HH:mm:ss" or just date part
                // Try parsing with standard ISO format
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                if (timestamp.contains("T")) {
                    inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                }

                Date date = inputFormat.parse(timestamp);
                if (date != null) {
                    SimpleDateFormat outputFormat = new SimpleDateFormat("'Đánh giá tháng' MM yyyy",
                            Locale.forLanguageTag("vi-VN"));
                    return outputFormat.format(date);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return timestamp;
        }
    }
}
