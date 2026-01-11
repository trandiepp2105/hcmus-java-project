package com.hotello.androidclient.ui.activity;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.hotello.androidclient.R;
import com.hotello.androidclient.ui.fragment.BookingHistoryFragment;
import com.hotello.androidclient.ui.fragment.HomeFragment;
import com.hotello.androidclient.ui.fragment.PlaceholderFragment;
import com.hotello.androidclient.ui.fragment.AccountFragment;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.fragment_container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // Don't apply padding to container, apply to child views if needed, or handle
            // in fragments
            // But for bottom nav overlay, we might need padding.
            // Let's leave it for now or just standard handling.
            return insets;
        });

        // Handle Bottom Navigation padding to avoid overlap with system bars if
        // EdgeToEdge is on
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bottom_navigation), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_explore) {
                selectedFragment = PlaceholderFragment.newInstance("Explore");
            } else if (itemId == R.id.nav_bookings) {
                selectedFragment = new BookingHistoryFragment();
            } else if (itemId == R.id.nav_saved) {
                selectedFragment = PlaceholderFragment.newInstance("Saved");
            } else if (itemId == R.id.nav_account) {
                selectedFragment = new AccountFragment();
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
                return true;
            }
            return false;
        });

        // Set default selection
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment())
                    .commit();
        }
    }
}
