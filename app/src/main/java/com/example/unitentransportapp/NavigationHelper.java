package com.example.unitentransportapp;

import android.app.Activity;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NavigationHelper {

    // Centralizes the setup logic for the bottom navigation bar across different activities
    public static void setupBottomNavigation(Activity activity, int currentItemId) {
        BottomNavigationView bottomNavigationView = activity.findViewById(R.id.bottomNavigation);
        bottomNavigationView.setSelectedItemId(currentItemId);

        // Listens for clicks on navigation items and switches between activities
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == currentItemId) return true;

            if (id == R.id.nav_home) {
                activity.startActivity(new Intent(activity, MainActivity.class));
                activity.overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_listings) {
                activity.startActivity(new Intent(activity, ListingsActivity.class));
                activity.overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_profile) {
                activity.startActivity(new Intent(activity, ProfileActivity.class));
                activity.overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }
}
