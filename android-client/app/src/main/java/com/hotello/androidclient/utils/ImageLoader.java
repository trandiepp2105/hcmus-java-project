package com.hotello.androidclient.utils;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.widget.ImageView;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Utility class for loading images from assets folder and URLs
 */
public class ImageLoader {

    /**
     * Load image from assets and set to ImageView
     * 
     * @param context   Context
     * @param imageView ImageView to set image
     * @param assetPath Path to image in assets folder (e.g., "hotel.jpg")
     */
    public static void loadImageFromAssets(Context context, ImageView imageView, String assetPath) {
        try {
            AssetManager assetManager = context.getAssets();
            InputStream inputStream = assetManager.open(assetPath);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            imageView.setImageBitmap(bitmap);
            inputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
            // Keep placeholder/default image if loading fails
        }
    }

    /**
     * Load bitmap from assets
     * 
     * @param context   Context
     * @param assetPath Path to image in assets folder
     * @return Bitmap or null if loading fails
     */
    public static Bitmap loadBitmapFromAssets(Context context, String assetPath) {
        try {
            AssetManager assetManager = context.getAssets();
            InputStream inputStream = assetManager.open(assetPath);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();
            return bitmap;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Load image from URL and set to ImageView
     * 
     * @param context   Context
     * @param imageView ImageView to set image
     * @param imageUrl  URL of the image
     */
    public static void loadImageFromUrl(Context context, ImageView imageView, String imageUrl) {
        android.util.Log.d("ImageLoader", "loadImageFromUrl: " + imageUrl);

        new Thread(() -> {
            try {
                android.util.Log.d("ImageLoader", "Thread started for: " + imageUrl);
                URL url = new URL(imageUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();

                int responseCode = connection.getResponseCode();
                android.util.Log.d("ImageLoader", "Response code: " + responseCode);

                InputStream input = connection.getInputStream();
                final Bitmap bitmap = BitmapFactory.decodeStream(input);

                android.util.Log.d("ImageLoader",
                        "Bitmap: " + (bitmap != null ? bitmap.getWidth() + "x" + bitmap.getHeight() : "NULL"));

                // Update UI on main thread
                imageView.post(() -> {
                    if (bitmap != null) {
                        imageView.setImageBitmap(bitmap);
                        android.util.Log.d("ImageLoader", "Image set successfully");
                    } else {
                        android.util.Log.w("ImageLoader", "Bitmap is null");
                    }
                });

                input.close();
                connection.disconnect();
            } catch (Exception e) {
                android.util.Log.e("ImageLoader", "Error loading image", e);
                e.printStackTrace();
            }
        }).start();
    }
}
