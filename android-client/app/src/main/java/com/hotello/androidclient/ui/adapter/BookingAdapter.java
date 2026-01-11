package com.hotello.androidclient.ui.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.hotello.androidclient.R;
import com.hotello.androidclient.dto.booking.BookingResponse;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(BookingUiModel booking);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public static class BookingUiModel {
        public Integer bookingId;
        public Integer partnerId;
        public String hotelName;
        public String bookingCode;
        public String status; // UPCOMING, ACTIVE, COMPLETED
        public String dateRange;
        public String price;
        public String imageUrl;
        public Boolean isReviewed;
        public String roomType;
        public BookingResponse fullResponse;

        public BookingUiModel(Integer bookingId, Integer partnerId, String hotelName, String bookingCode, String status,
                String dateRange, String price,
                String imageUrl, Boolean isReviewed, String roomType, BookingResponse fullResponse) {
            this.bookingId = bookingId;
            this.partnerId = partnerId;
            this.hotelName = hotelName;
            this.bookingCode = bookingCode;
            this.status = status;
            this.dateRange = dateRange;
            this.price = price;
            this.imageUrl = imageUrl;
            this.isReviewed = isReviewed;
            this.roomType = roomType;
            this.fullResponse = fullResponse;
        }
    }

    private List<BookingUiModel> bookings;
    private final Context context;

    public BookingAdapter(Context context, List<BookingUiModel> bookings) {
        this.context = context;
        this.bookings = bookings;
    }

    public void updateData(List<BookingUiModel> newBookings) {
        this.bookings = newBookings;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingUiModel booking = bookings.get(position);
        holder.hotelName.setText(booking.hotelName);
        holder.bookingCode.setText(booking.bookingCode);
        holder.dateRange.setText(booking.dateRange);
        holder.price.setText(booking.price);

        // Chip style based on status
        if ("UPCOMING".equals(booking.status)) {
            holder.statusChip.setText("Sắp tới");
            holder.statusChip
                    .setChipBackgroundColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#0096FF")));
        } else if ("ACTIVE".equals(booking.status)) {
            holder.statusChip.setText("Đang ở");
            holder.statusChip
                    .setChipBackgroundColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#4CAF50")));
        } else {
            holder.statusChip.setText("Hoàn thành");
            holder.statusChip
                    .setChipBackgroundColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#757575")));
        }

        if (booking.imageUrl != null && !booking.imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(booking.imageUrl)
                    .placeholder(R.drawable.hotel_placeholder)
                    .error(R.drawable.hotel_placeholder)
                    .into(holder.image);
        } else {
            holder.image.setImageResource(R.drawable.hotel_placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(booking);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView hotelName, bookingCode, dateRange, price;
        Chip statusChip;
        ImageView image;

        public ViewHolder(View v) {
            super(v);
            hotelName = v.findViewById(R.id.tv_booking_hotel_name);
            bookingCode = v.findViewById(R.id.tv_booking_code);
            dateRange = v.findViewById(R.id.tv_booking_dates);
            price = v.findViewById(R.id.tv_booking_price);
            statusChip = v.findViewById(R.id.chip_booking_status);
            image = v.findViewById(R.id.iv_booking_image);
        }
    }
}
