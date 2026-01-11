package com.hotello.androidclient.ui.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hotello.androidclient.R;
import com.hotello.androidclient.data.model.RecentlyViewedHotel;

import java.util.List;
import java.util.Locale;

public class RecentlyViewedAdapter extends RecyclerView.Adapter<RecentlyViewedAdapter.ViewHolder> {

    private List<RecentlyViewedHotel> hotels;
    private final Context context;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(RecentlyViewedHotel hotel);
    }

    public RecentlyViewedAdapter(Context context, List<RecentlyViewedHotel> hotels, OnItemClickListener listener) {
        this.context = context;
        this.hotels = hotels;
        this.listener = listener;
    }

    public void updateData(List<RecentlyViewedHotel> newHotels) {
        this.hotels = newHotels;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recently_viewed_hotel, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecentlyViewedHotel hotel = hotels.get(position);

        holder.tvHotelName.setText(hotel.getName());
        // Rating is already on 5-point scale
        holder.tvRatingScore.setText(String.format(Locale.getDefault(), "%.1f/5", hotel.getRating()));
        holder.tvReviewCount.setText(String.format(Locale.getDefault(), " - %d đánh giá", hotel.getReviewCount()));

        // Set Stars
        int stars = (int) Math.round(hotel.getRating());
        StringBuilder starStr = new StringBuilder();
        for (int i = 0; i < stars; i++)
            starStr.append("⭐");
        holder.tvStarRating.setText(starStr.toString());

        // Format Currency (Simple for now)
        holder.tvBasePrice.setText(String.format(Locale.getDefault(), "%,.0f VND", hotel.getBasePrice()));
        holder.tvBasePrice.setPaintFlags(holder.tvBasePrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

        holder.tvFinalPrice.setText(String.format(Locale.getDefault(), "%,.0f VND", hotel.getPrice()));

        if (hotel.getPrimaryImageUrl() != null && !hotel.getPrimaryImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(hotel.getPrimaryImageUrl())
                    .placeholder(R.drawable.hotel_placeholder) // Ensure this exists
                    .error(R.drawable.hotel_placeholder)
                    .into(holder.ivHotelImage);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(hotel);
            }
        });
    }

    @Override
    public int getItemCount() {
        return hotels != null ? hotels.size() : 0;
    }

    // Creating a placeholder drawable if it doesn't exist is tricky without
    // context,
    // assuming R.drawable.ic_hotel or similar exists or logic handles it.

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivHotelImage;
        TextView tvHotelName;
        TextView tvStarRating;
        TextView tvRatingScore;
        TextView tvReviewCount;
        TextView tvBasePrice;
        TextView tvFinalPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivHotelImage = itemView.findViewById(R.id.iv_hotel_image);
            tvHotelName = itemView.findViewById(R.id.tv_hotel_name);
            tvRatingScore = itemView.findViewById(R.id.tv_rating_score);
            tvStarRating = itemView.findViewById(R.id.tv_star_rating);
            tvReviewCount = itemView.findViewById(R.id.tv_review_count);
            tvBasePrice = itemView.findViewById(R.id.tv_base_price);
            tvFinalPrice = itemView.findViewById(R.id.tv_final_price);
        }
    }
}
