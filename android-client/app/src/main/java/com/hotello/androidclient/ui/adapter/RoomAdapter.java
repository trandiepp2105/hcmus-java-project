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
import com.hotello.androidclient.dto.room.RoomResponse;
import com.hotello.androidclient.utils.ImageLoader;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private Context context;
    private List<RoomResponse> rooms;
    private OnRoomClickListener listener;

    public interface OnRoomClickListener {
        void onBookRoomClick(RoomResponse room);

        void onRoomClick(RoomResponse room);
    }

    public RoomAdapter(Context context) {
        this.context = context;
        this.rooms = new ArrayList<>();
    }

    public void setRooms(List<RoomResponse> rooms) {
        this.rooms = rooms != null ? rooms : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnRoomClickListener(OnRoomClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        RoomResponse room = rooms.get(position);
        holder.bind(room);
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    class RoomViewHolder extends RecyclerView.ViewHolder {
        ImageView ivRoomImage;
        TextView tvRoomName;
        TextView tvRoomSize;
        TextView tvBedInfo;
        TextView tvGuestCapacity;
        TextView tvFeatures;
        TextView tvRoomPrice;
        TextView btnBookRoom;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            ivRoomImage = itemView.findViewById(R.id.iv_room_image);
            tvRoomName = itemView.findViewById(R.id.tv_room_name);
            tvRoomSize = itemView.findViewById(R.id.tv_room_size);
            tvBedInfo = itemView.findViewById(R.id.tv_bed_info);
            tvGuestCapacity = itemView.findViewById(R.id.tv_guest_capacity);
            tvFeatures = itemView.findViewById(R.id.tv_features);
            tvRoomPrice = itemView.findViewById(R.id.tv_room_price);
            btnBookRoom = itemView.findViewById(R.id.btn_book_room);
        }

        public void bind(RoomResponse room) {
            // Room name
            tvRoomName.setText(room.getRoomTypeName() != null ? room.getRoomTypeName() : "Phòng");

            // Room size
            if (room.getRoomTypeSize() != null) {
                tvRoomSize.setText(room.getRoomTypeSize().intValue() + " m²");
            } else {
                tvRoomSize.setText("25 m²");
            }

            // Bed info (mock for now - you can add this to Room entity)
            tvBedInfo.setText("1 Giường đôi");

            // Guest capacity
            if (room.getRoomTypeCapacity() != null) {
                tvGuestCapacity.setText(room.getRoomTypeCapacity() + " khách");
            } else {
                tvGuestCapacity.setText("2 khách");
            }

            // Features
            List<String> features = new ArrayList<>();
            features.add("Miễn phí hủy");
            features.add("Bữa sáng");
            tvFeatures.setText(String.join(" • ", features));

            // Price
            if (room.getRoomTypePrice() != null) {
                NumberFormat formatter = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
                tvRoomPrice.setText(formatter.format(room.getRoomTypePrice()));
            } else {
                tvRoomPrice.setText("N/A");
            }

            // Load room image (using placeholder for now)
            ivRoomImage.setImageResource(R.drawable.sample_room);

            // Book button click
            btnBookRoom.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBookRoomClick(room);
                }
            });

            // Item click (Background)
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRoomClick(room);
                }
            });
        }
    }
}
