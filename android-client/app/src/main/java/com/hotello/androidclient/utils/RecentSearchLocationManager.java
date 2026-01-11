package com.hotello.androidclient.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hotello.androidclient.data.model.RecentSearchLocation;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

/**
 * Manager class for storing and retrieving recently searched locations
 * Maintains a buffer of the 2 most recent location searches
 */
public class RecentSearchLocationManager {
    private static final String PREF_NAME = "hotello_prefs";
    private static final String KEY_RECENT_LOCATIONS = "recent_search_locations";
    private static final int MAX_SIZE = 2; // Only keep 2 most recent

    private final SharedPreferences sharedPreferences;
    private final Gson gson;

    public RecentSearchLocationManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    /**
     * Add a location to recent searches
     * If location already exists, it will be moved to the top
     * If buffer is full (2 items), oldest will be removed
     *
     * @param location The location to add
     */
    public void addLocation(RecentSearchLocation location) {
        LinkedList<RecentSearchLocation> list = getRecentLocationsList();

        // Remove if exists (to move to top)
        Iterator<RecentSearchLocation> iterator = list.iterator();
        while (iterator.hasNext()) {
            RecentSearchLocation item = iterator.next();
            if (item.getAddress().equals(location.getAddress())) {
                iterator.remove();
                break;
            }
        }

        // Add to first position (most recent)
        list.addFirst(location);

        // Maintain buffer size of 2
        if (list.size() > MAX_SIZE) {
            list.removeLast(); // Remove oldest
        }

        saveList(list);
    }

    /**
     * Get all recently searched locations
     *
     * @return List of recent locations (max 2), ordered by most recent first
     */
    public List<RecentSearchLocation> getRecentLocations() {
        return new ArrayList<>(getRecentLocationsList());
    }

    /**
     * Clear all recent search locations
     */
    public void clearAll() {
        sharedPreferences.edit().remove(KEY_RECENT_LOCATIONS).apply();
    }

    /**
     * Get the stored list from SharedPreferences
     */
    private LinkedList<RecentSearchLocation> getRecentLocationsList() {
        String json = sharedPreferences.getString(KEY_RECENT_LOCATIONS, null);
        if (json == null) {
            return new LinkedList<>();
        }
        Type type = new TypeToken<LinkedList<RecentSearchLocation>>() {
        }.getType();
        return gson.fromJson(json, type);
    }

    /**
     * Save the list to SharedPreferences
     */
    private void saveList(List<RecentSearchLocation> list) {
        String json = gson.toJson(list);
        sharedPreferences.edit().putString(KEY_RECENT_LOCATIONS, json).apply();
    }
}
