package com.example.studymate;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class DashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private BottomAppBar bottomAppBar;
    private FloatingActionButton fabAddTask;
    private int loggedInUserId;
    private SharedViewModel sharedViewModel;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize BottomAppBar and set it as the support action bar
        bottomAppBar = findViewById(R.id.bottom_app_bar);
        setSupportActionBar(bottomAppBar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Home");
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        fabAddTask = findViewById(R.id.fab_add_task);

        // Set click listener for FAB
        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, AddTaskActivity.class);
            intent.putExtra("USER_ID", loggedInUserId);
            startActivity(intent);
        });

        // Get the USER_ID passed from MainActivity
        loggedInUserId = getIntent().getIntExtra("USER_ID", -1);

        // Fallback: If for some reason intent doesn't have it, try SharedPreferences
        if (loggedInUserId == -1) {
            SharedPreferences sharedPreferences = getSharedPreferences("StudyMatePrefs", Context.MODE_PRIVATE);
            loggedInUserId = sharedPreferences.getInt("user_id", -1);
        }

        if (loggedInUserId == -1) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        databaseHelper = new DatabaseHelper(this);
        sharedViewModel = new ViewModelProvider(this).get(SharedViewModel.class);

        // Set initial fragment to MainDashboardFragment (Home screen with welcome and cards)
        if (savedInstanceState == null) {
            MainDashboardFragment initialFragment = new MainDashboardFragment();
            Bundle initialArgs = new Bundle();
            initialArgs.putInt("USER_ID", loggedInUserId);
            initialFragment.setArguments(initialArgs);
            loadFragment(initialFragment);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Home");
            }
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }

        // *** CORRECTED LOGIC ***

        // 1. Handle main navigation for fragments
        bottomNavigationView.setOnItemSelectedListener(this::onNavigationItemSelected);

        // 2. Handle secondary actions like "Profile" using the toolbar's listener
        bottomAppBar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id





















                    w.activity_profile) {
                // Profile is an Activity, not a fragment
                Intent profileIntent = new Intent(DashboardActivity.this, ProfileActivity.class);
                profileIntent.putExtra("USER_ID", loggedInUserId);
                startActivity(profileIntent);
                return true; // We've handled this menu item click
            }
            return false; // Let other handlers deal with it
        });
    }

    private boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment selectedFragment = null;
        String title = "";

        // This listener now ONLY handles fragment switching
        if (item.getItemId() == R.id.nav_home) {
            selectedFragment = new MainDashboardFragment();
            title = "Home";
        } else if (item.getItemId() == R.id.nav_tasks) {
            selectedFragment = new TasksFragment();
            title = "My Tasks";
        } else if (item.getItemId() == R.id.nav_planner) {
            selectedFragment = new PlannerFragment();
            title = "Planner";
        } else if (item.getItemId() == R.id.nav_progress) {
            selectedFragment = new ProgressFragment();
            title = "Progress";
        }
        // The "Profile" logic has been removed from here

        if (selectedFragment != null) {
            // Pass the userId to the fragment
            Bundle args = new Bundle();
            args.putInt("USER_ID", loggedInUserId);
            selectedFragment.setArguments(args);

            loadFragment(selectedFragment);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(title);
            }
            return true;
        }
        return false;
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Fragments will refresh their data in their own onResume() methods
    }
}
