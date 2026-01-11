package com.hotello.androidclient.ui.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotello.androidclient.R;
import com.hotello.androidclient.model.Hotel;

import java.util.List;

public class HotelAdapter extends RecyclerView.Adapter<HotelAdapter.HotelViewHolder> {

    private List<Hotel> hotelList;
    private OnHotelClickListener listener;

    public interface OnHotelClickListener {
        void onHotelClick(Hotel hotel);

        void onSaveClick(Hotel hotel);
    }

    public HotelAdapter(List<Hotel> hotelList, OnHotelClickListener listener) {
        this.hotelList = hotelList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HotelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hotel_card, parent, false);
        return new HotelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HotelViewHolder holder, int position) {
        Hotel hotel = hotelList.get(position);
        holder.bind(hotel, listener);
    }

    @Override
    public int getItemCount() {
        return hotelList != null ? hotelList.size() : 0;
    }

    public void updateData(List<Hotel> newHotelList) {
        this.hotelList = newHotelList;
        notifyDataSetChanged();
    }

    static class HotelViewHolder extends RecyclerView.ViewHolder {
        // Views
        private ImageView imgThumbnail1;
        private TextView tvHotelName;
        private TextView tvRating;
        private TextView tvReviewsCount;
        private TextView tvPropertyType;
        private TextView tvStarRating;
        private TextView tvLocation;
        private TextView tvOriginalPrice;
        private TextView tvCurrentPrice;
        private TextView tvPriceDetails;
        private TextView tvAvailability;

        public HotelViewHolder(@NonNull View itemView) {
            super(itemView);

            // Initialize views
            imgThumbnail1 = itemView.findViewById(R.id.img_thumbnail_1);
            tvHotelName = itemView.findViewById(R.id.tv_hotel_name);
            tvRating = itemView.findViewById(R.id.tv_rating);
            tvReviewsCount = itemView.findViewById(R.id.tv_reviews_count);
            tvPropertyType = itemView.findViewById(R.id.tv_property_type);
            tvStarRating = itemView.findViewById(R.id.tv_star_rating);
            tvLocation = itemView.findViewById(R.id.tv_location);
            tvOriginalPrice = itemView.findViewById(R.id.tv_original_price);
            tvCurrentPrice = itemView.findViewById(R.id.tv_current_price);
            tvPriceDetails = itemView.findViewById(R.id.tv_price_details);
            tvAvailability = itemView.findViewById(R.id.tv_availability);
        }

        public void bind(Hotel hotel, OnHotelClickListener listener) {
            // Set hotel name and location
            tvHotelName.setText(hotel.getName());
            tvLocation.setText(hotel.getLocation());

            // Set property type
            tvPropertyType.setText(hotel.getPropertyType());

            // Set star rating
            int stars = (int) Math.round(hotel.getRating());
            StringBuilder starStr = new StringBuilder();
            for (int i = 0; i < stars; i++)
                starStr.append("⭐");
            tvStarRating.setText(starStr.toString());

            // Set rating
            tvRating.setText(String.valueOf(hotel.getRating()));
            tvReviewsCount.setText(itemView.getContext().getString(
                    R.string.reviews_count, hotel.getReviewsCount()));

            // Set prices
            tvOriginalPrice.setText(hotel.getOriginalPrice());
            tvOriginalPrice.setPaintFlags(tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            tvCurrentPrice.setText(hotel.getCurrentPrice());
            tvPriceDetails.setText(hotel.getPriceDetails());

            // Set availability warning (only show when < 10 rooms)
            if (hotel.getRoomsAvailable() > 0 && hotel.getRoomsAvailable() < 10) {
                // Low availability - ORANGE warning
                if (hotel.getRoomsAvailable() < 5) {
                    tvAvailability.setText(itemView.getContext().getString(
                            R.string.rooms_available_warning, hotel.getRoomsAvailable()));
                } else {
                    tvAvailability.setText(itemView.getContext().getString(
                            R.string.rooms_available, hotel.getRoomsAvailable()));
                }
                tvAvailability.setTextColor(itemView.getContext().getResources().getColor(R.color.price_orange));
                tvAvailability.setVisibility(View.VISIBLE);
            } else {
                // 10+ rooms or 0 rooms - HIDE
                tvAvailability.setVisibility(View.GONE);
            }

            // Load main hotel image from URL if available
            if (hotel.getMainImageUrl() != null && !hotel.getMainImageUrl().isEmpty()) {
                com.hotello.androidclient.utils.ImageLoader.loadImageFromUrl(
                        itemView.getContext(),
                        imgThumbnail1,
                        hotel.getMainImageUrl());
            } else {
                // No image available - leave ImageView empty
                // imgThumbnail1.setImageResource(R.drawable.placeholder_hotel);
            }

            // Click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHotelClick(hotel);
                }
            });
        }
    }
}
