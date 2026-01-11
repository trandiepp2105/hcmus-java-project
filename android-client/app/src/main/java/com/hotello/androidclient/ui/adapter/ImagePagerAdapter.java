package com.hotello.androidclient.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.hotello.androidclient.R;
import com.hotello.androidclient.utils.ImageLoader;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for hotel image gallery carousel using ViewPager2
 */
public class ImagePagerAdapter extends RecyclerView.Adapter<ImagePagerAdapter.ImageViewHolder> {

    private final Context context;
    private List<String> imageUrls;

    public ImagePagerAdapter(Context context) {
        this.context = context;
        this.imageUrls = new ArrayList<>();
    }

    public void setImages(List<String> imageUrls) {
        this.imageUrls = imageUrls != null ? imageUrls : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_image_pager, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        String imageUrl = imageUrls.get(position);
        holder.bind(imageUrl);
    }

    @Override
    public int getItemCount() {
        return imageUrls.size();
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        private final ImageView imageView;
        private final Context context;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();
            imageView = itemView.findViewById(R.id.iv_page_image);
        }

        public void bind(String imageUrl) {
            if (imageUrl != null && !imageUrl.isEmpty()) {
                ImageLoader.loadImageFromUrl(context, imageView, imageUrl);
            } else {
                imageView.setImageResource(R.drawable.sample_room);
            }
        }
    }
}
