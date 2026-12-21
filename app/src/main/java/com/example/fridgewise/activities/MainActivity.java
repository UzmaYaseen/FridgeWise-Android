package com.example.fridgewise.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.example.fridgewise.R;
import com.example.fridgewise.fragments.DashboardFragment;
import com.example.fridgewise.fragments.FridgeFragment;
import com.example.fridgewise.fragments.ListsFragment;
import com.example.fridgewise.fragments.RecipesFragment;
import com.example.fridgewise.utils.ExpiryWorker;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import java.util.concurrent.TimeUnit;

// Main container Activity hosting Bottom Navigation, 4 Fragments, Top Bar actions, and Background Workers
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Load the main XML layout containing the top header, fragment container, and bottom navigation bar
        setContentView(R.layout.activity_main);

        // Request runtime POST_NOTIFICATIONS permission on Android 13 (API 33) and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        // Run an immediate background check for expiring/expired food items when the app opens
        OneTimeWorkRequest instantCheck = new OneTimeWorkRequest.Builder(ExpiryWorker.class).build();
        WorkManager.getInstance(this).enqueue(instantCheck);

        // Schedule a daily (every 24 hours) periodic background worker to check expiry dates automatically
        PeriodicWorkRequest expiryWork = new PeriodicWorkRequest.Builder(ExpiryWorker.class, 24, TimeUnit.HOURS).build();
        WorkManager.getInstance(this).enqueueUniquePeriodicWork("ExpiryCheck", ExistingPeriodicWorkPolicy.KEEP, expiryWork);

        // Top Bar Settings button: navigates to SettingsActivity (Wave UI, Glide, SharedPreferences & Firestore)
        findViewById(R.id.btnSettings).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SettingsActivity.class)));

        // Top Bar Logout button: signs out the current Firebase user and returns to LoginActivity (Lab 11)
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            // Close MainActivity so the user cannot navigate back without logging in again
            finish();
        });

        // Initialize BottomNavigationView (Lab 6)
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // Load DashboardFragment as the default home screen when MainActivity starts
        loadFragment(new DashboardFragment());

        // Handle clicks on the 4 bottom navigation tabs and swap fragments dynamically
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected = null;
            int id = item.getItemId();

            // Match the clicked menu item ID to its corresponding Fragment
            if (id == R.id.nav_dashboard) selected = new DashboardFragment();
            else if (id == R.id.nav_fridge) selected = new FridgeFragment();
            else if (id == R.id.nav_recipes) selected = new RecipesFragment();
            else if (id == R.id.nav_lists) selected = new ListsFragment();

            // Replace the current fragment in the container if a valid tab was selected
            if (selected != null) loadFragment(selected);
            return true;
        });
    }

    // Helper method that uses FragmentManager to replace the active fragment inside fragmentContainer (Lab 6)
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}