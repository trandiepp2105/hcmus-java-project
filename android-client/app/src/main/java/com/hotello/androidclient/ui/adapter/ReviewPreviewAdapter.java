package com.hotello.androidclient.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.review.ReviewResponse;

import java.util.List;

/**
 * Adapter for horizontal review preview in RoomListActivity
 * Shows truncated review cards for quick preview
 */
public class ReviewPreviewAdapter extends RecyclerView.Adapter<ReviewPreviewAdapter.ViewHolder> {

    private List<ReviewResponse> reviews;
    private OnViewAllClickListener viewAllListener;

    public interface OnViewAllClickListener {
        void onViewAllClick();
    }

    public ReviewPreviewAdapter(List<ReviewResponse> reviews, OnViewAllClickListener listener) {
        this.reviews = reviews;
        this.viewAllListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review_preview, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReviewResponse review = reviews.get(position);
        holder.bind(review);
    }

    @Override
    public int getItemCount() {
        return Math.min(reviews.size(), 5); // Show max 5 reviews
    }

    public void updateReviews(List<ReviewResponse> newReviews) {
        this.reviews = newReviews;
        notifyDataSetChanged();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView reviewText;
        private final TextView reviewerName;
        private final TextView reviewRating;
        private final ImageView reviewImage;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            reviewText = itemView.findViewById(R.id.review_text);
            reviewerName = itemView.findViewById(R.id.reviewer_name);
            reviewRating = itemView.findViewById(R.id.review_rating);
            reviewImage = itemView.findViewById(R.id.review_image);
        }

        void bind(ReviewResponse review) {
            // Set review text
            reviewText.setText(review.getComment() != null ? review.getComment() : "");

            // Set reviewer name with masking for privacy
            String displayName = review.getUserName();
            if (displayName != null && displayName.length() > 2) {
                // Mask name: "Nguyen V. A." format
                String[] parts = displayName.split(" ");
                if (parts.length >= 2) {
                    StringBuilder masked = new StringBuilder();
                    masked.append(parts[0].charAt(0)).append("***");
                    for (int i = 1; i < parts.length; i++) {
                        masked.append(" ").append(parts[i].charAt(0)).append(".");
                    }
                    displayName = masked.toString();
                }
            }
            reviewerName.setText(displayName != null ? displayName : "Khách");

            // Set rating (convert from 1-5)
            double displayRating = review.getRating() != null
                    ? review.getRating()
                    : 0;
            reviewRating.setText(String.format("%.1f/5", displayRating));

            // Hide review image since media is not available in current DTO
            reviewImage.setVisibility(View.GONE);
        }
    }
}
