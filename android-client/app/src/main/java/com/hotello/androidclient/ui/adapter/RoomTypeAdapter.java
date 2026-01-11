package com.hotello.androidclient.ui.adapter;

import android.content.Context;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.roomtype.RoomTypeResponse;
import com.hotello.androidclient.utils.ImageLoader;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RoomTypeAdapter extends RecyclerView.Adapter<RoomTypeAdapter.RoomTypeViewHolder> {

    private Context context;
    private List<RoomTypeResponse> roomTypes;
    private OnRoomTypeClickListener listener;

    public interface OnRoomTypeClickListener {
        void onBookRoomTypeClick(RoomTypeResponse roomType);

        void onRoomTypeClick(RoomTypeResponse roomType);
    }

    public RoomTypeAdapter(Context context) {
        this.context = context;
        this.roomTypes = new ArrayList<>();
    }

    public void setRoomTypes(List<RoomTypeResponse> roomTypes) {
        this.roomTypes = roomTypes != null ? roomTypes : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnRoomTypeClickListener(OnRoomTypeClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomTypeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_room_type, parent, false);
        return new RoomTypeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomTypeViewHolder holder, int position) {
        RoomTypeResponse roomType = roomTypes.get(position);
        holder.bind(roomType);
    }

    @Override
    public int getItemCount() {
        return roomTypes.size();
    }

    class RoomTypeViewHolder extends RecyclerView.ViewHolder {
        ImageView ivRoomImage;
        TextView tvRoomName;
        TextView tvRoomSize;
        TextView tvBedInfo;
        TextView tvGuestCapacity;
        TextView tvFeatures;
        TextView tvRoomPrice;
        TextView tvOriginalPrice;
        TextView tvTaxInfo;
        TextView tvRoomCountWarning;
        TextView tvDealBadge;
        TextView btnBookRoom;
        TextView tvSoldOut;
        View overlayView;

        public RoomTypeViewHolder(@NonNull View itemView) {
            super(itemView);
            ivRoomImage = itemView.findViewById(R.id.iv_room_image);
            tvRoomName = itemView.findViewById(R.id.tv_room_name);
            tvRoomSize = itemView.findViewById(R.id.tv_room_size);
            tvBedInfo = itemView.findViewById(R.id.tv_bed_info);
            tvGuestCapacity = itemView.findViewById(R.id.tv_guest_capacity);
            tvFeatures = itemView.findViewById(R.id.tv_features);
            tvRoomPrice = itemView.findViewById(R.id.tv_room_price);
            tvOriginalPrice = itemView.findViewById(R.id.tv_original_price);
            tvTaxInfo = itemView.findViewById(R.id.tv_tax_info);
            tvRoomCountWarning = itemView.findViewById(R.id.tv_room_count_warning);
            tvDealBadge = itemView.findViewById(R.id.tv_deal_badge);
            btnBookRoom = itemView.findViewById(R.id.btn_book_room);
            tvSoldOut = itemView.findViewById(R.id.tv_sold_out);
            overlayView = itemView.findViewById(R.id.overlay_sold_out);
        }

        public void bind(RoomTypeResponse roomType) {
            // Room type name
            tvRoomName.setText(roomType.getTypeName() != null ? roomType.getTypeName() : "Phòng");

            // Room size - using maxCapacity as size indicator
            if (roomType.getMaxCapacity() != null) {
                tvRoomSize.setText(roomType.getMaxCapacity() + " m²");
            } else {
                tvRoomSize.setText("25 m²");
            }

            // Bed info - use description field
            if (roomType.getDescription() != null && !roomType.getDescription().isEmpty()) {
                tvBedInfo.setText(roomType.getDescription());
            } else {
                tvBedInfo.setText("1 Giường đôi");
            }

            // Guest capacity
            if (roomType.getBaseCapacity() != null) {
                tvGuestCapacity.setText(roomType.getBaseCapacity() + " khách");
            } else {
                tvGuestCapacity.setText("2 khách");
            }

            // Features
            tvFeatures.setText("Miễn phí hủy • Bữa sáng");

            // Pricing logic
            NumberFormat formatter = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));

            if (roomType.getPrice() != null) {
                // Discounted/current price
                tvRoomPrice.setText(formatter.format(roomType.getPrice()));

                // Base price (original price) - always show with strikethrough if exists
                if (roomType.getBasePrice() != null) {
                    tvOriginalPrice.setVisibility(View.VISIBLE);
                    tvOriginalPrice.setText(formatter.format(roomType.getBasePrice()) + " VND");
                    tvOriginalPrice.setPaintFlags(
                            tvOriginalPrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);

                    // Show deal badge if there's a discount
                    if (roomType.getBasePrice().compareTo(roomType.getPrice()) > 0) {
                        double discount = 100
                                - (roomType.getPrice().doubleValue() / roomType.getBasePrice().doubleValue() * 100);
                        if (discount > 0) {
                            tvDealBadge.setVisibility(View.VISIBLE);
                            tvDealBadge.setText("🏷 StayNOW Deal! Tiết kiệm " + String.format("%.0f", discount) + "%");
                        } else {
                            tvDealBadge.setVisibility(View.GONE);
                        }
                    } else {
                        tvDealBadge.setVisibility(View.GONE);
                    }
                } else {
                    tvOriginalPrice.setVisibility(View.GONE);
                    tvDealBadge.setVisibility(View.GONE);
                }

                // Price with tax
                if (roomType.getTotalPriceWithTax() != null) {
                    tvTaxInfo.setText("Tổng giá " + formatter.format(roomType.getTotalPriceWithTax()) + " VND");
                } else {
                    // Fallback: 10% VAT
                    double priceWithTax = roomType.getPrice().doubleValue() * 1.1;
                    tvTaxInfo.setText("Tổng giá " + formatter.format(priceWithTax) + " VND");
                }
            } else {
                tvRoomPrice.setText("N/A");
                tvOriginalPrice.setVisibility(View.GONE);
                tvDealBadge.setVisibility(View.GONE);
                tvTaxInfo.setText("");
            }

            // Room count warning (show if <= 5 rooms available)
            Long availableCount = roomType.getAvailableRoomCount();
            if (availableCount != null && availableCount > 0 && availableCount <= 5) {
                tvRoomCountWarning.setVisibility(View.VISIBLE);
                tvRoomCountWarning.setText("Chỉ còn " + availableCount + " phòng");
            } else {
                tvRoomCountWarning.setVisibility(View.GONE);
            }

            // Load room image
            if (roomType.getImageUrl() != null && !roomType.getImageUrl().isEmpty()) {
                ImageLoader.loadImageFromUrl(context, ivRoomImage, roomType.getImageUrl());
            } else {
                ivRoomImage.setImageResource(R.drawable.sample_room);
            }

            // Handle availability state
            boolean isAvailable = roomType.isAvailable();

            if (isAvailable) {
                // Room available - normal state
                if (tvSoldOut != null)
                    tvSoldOut.setVisibility(View.GONE);
                if (overlayView != null)
                    overlayView.setVisibility(View.GONE);
                btnBookRoom.setEnabled(true);
                btnBookRoom.setAlpha(1.0f);
                btnBookRoom.setText("Đặt phòng");
                btnBookRoom.setBackgroundResource(R.drawable.rounded_button_blue);

                // Reset image color
                ivRoomImage.setColorFilter(null);

                // Book button click
                btnBookRoom.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onBookRoomTypeClick(roomType);
                    }
                });
            } else {
                // ... (sold out logic)
                btnBookRoom.setOnClickListener(null);
            }

            // Item click (Background) - Navigate to details regardless of availability
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRoomTypeClick(roomType);
                }
            });
        }
    }
}
