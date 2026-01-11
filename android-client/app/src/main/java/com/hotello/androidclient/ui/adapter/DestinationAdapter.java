package com.hotello.androidclient.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hotello.androidclient.R;
import com.hotello.androidclient.data.model.Destination;

import java.util.List;

public class DestinationAdapter extends RecyclerView.Adapter<DestinationAdapter.DestinationViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Destination destination);
    }

    private final List<Destination> destinations;
    private final OnItemClickListener listener;

    public DestinationAdapter(List<Destination> destinations, OnItemClickListener listener) {
        this.destinations = destinations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DestinationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_destination, parent, false);
        return new DestinationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DestinationViewHolder holder, int position) {
        holder.bind(destinations.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return destinations.size();
    }

    public void updateDestinations(List<Destination> newDestinations) {
        this.destinations.clear();
        this.destinations.addAll(newDestinations);
        notifyDataSetChanged();
    }

    static class DestinationViewHolder extends RecyclerView.ViewHolder {
        TextView destinationName;
        TextView destinationSubName;
        TextView destinationTag;
        TextView destinationStayCount;

        DestinationViewHolder(@NonNull View itemView) {
            super(itemView);
            destinationName = itemView.findViewById(R.id.destination_name);
            destinationSubName = itemView.findViewById(R.id.destination_sub_name);
            destinationTag = itemView.findViewById(R.id.destination_tag);
            destinationStayCount = itemView.findViewById(R.id.destination_stay_count);
        }

        public void bind(final Destination destination, final OnItemClickListener listener) {
            destinationName.setText(destination.getName());
            destinationSubName.setText(destination.getSubName());
            destinationTag.setText(destination.getTag());
            destinationStayCount.setText(destination.getStayCount());
            itemView.setOnClickListener(v -> listener.onItemClick(destination));
        }
    }
}
