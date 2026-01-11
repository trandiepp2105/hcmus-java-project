package com.hotello.androidclient.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hotello.androidclient.data.model.RecentlyViewedHotel;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class RecentlyViewedManager {
    private static final String PREF_NAME = "hotello_prefs";
    private static final String KEY_RECENTLY_VIEWED = "recently_viewed_hotels";
    private static final int MAX_SIZE = 30;

    private final SharedPreferences sharedPreferences;
    private final Gson gson;

    public RecentlyViewedManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    public void addHotel(RecentlyViewedHotel hotel) {
        LinkedList<RecentlyViewedHotel> list = getRecentlyViewedList();

        // Remove if exists (to move to top)
        Iterator<RecentlyViewedHotel> iterator = list.iterator();
        while (iterator.hasNext()) {
            RecentlyViewedHotel item = iterator.next();
            if (item.getPartnerId() == hotel.getPartnerId()) {
                iterator.remove();
                break;
            }
        }

        // Add to first
        list.addFirst(hotel);

        // Check size
        if (list.size() > MAX_SIZE) {
            list.removeLast();
        }

        saveList(list);
    }

    public List<RecentlyViewedHotel> getRecentlyViewed() {
        return getRecentlyViewedList();
    }

    private LinkedList<RecentlyViewedHotel> getRecentlyViewedList() {
        String json = sharedPreferences.getString(KEY_RECENTLY_VIEWED, null);
        if (json == null) {
            return new LinkedList<>();
        }
        Type type = new TypeToken<LinkedList<RecentlyViewedHotel>>() {
        }.getType();
        return gson.fromJson(json, type);
    }

    private void saveList(List<RecentlyViewedHotel> list) {
        String json = gson.toJson(list);
        sharedPreferences.edit().putString(KEY_RECENTLY_VIEWED, json).apply();
    }
}
