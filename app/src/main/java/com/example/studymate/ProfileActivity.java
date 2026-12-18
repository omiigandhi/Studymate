package com.example.studymate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivProfilePicture;
    private TextView tvUserName;
    private TextView tvUserEmail;
    private LinearLayout layoutEditProfile;
    private LinearLayout layoutChangePassword;
    private LinearLayout layoutNotifications;
    private LinearLayout layoutAbout;
    private Button btnLogout;
    private Toolbar toolbar;

    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private int userId;
    private String userEmail;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize DatabaseHelper and SharedPreferences
        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("StudyMatePrefs", MODE_PRIVATE);

        // Get user data from intent
        userId = getIntent().getIntExtra("USER_ID", -1);
        userEmail = getIntent().getStringExtra("USER_EMAIL");

        // Find views
        toolbar = findViewById(R.id.toolbar);
        ivProfilePicture = findViewById(R.id.iv_profile_picture);
        tvUserName = findViewById(R.id.tv_user_name);
        tvUserEmail = findViewById(R.id.tv_user_email);
        layoutEditProfile = findViewById(R.id.layout_edit_profile);
        layoutChangePassword = findViewById(R.id.layout_change_password);
        layoutNotifications = findViewById(R.id.layout_notifications);
        layoutAbout = findViewById(R.id.layout_about);
        btnLogout = findViewById(R.id.btn_logout);

        // Setup toolbar
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Profile");
        }

        // Toolbar back button
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Load user profile data
        loadUserProfile();

        // Edit Profile click
        layoutEditProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "Edit Profile - Coming Soon", Toast.LENGTH_SHORT).show();
            }
        });

        // Change Password click
        layoutChangePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "Change Password - Coming Soon", Toast.LENGTH_SHORT).show();
            }
        });

        // Notifications click
        layoutNotifications.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this, "Notifications - Coming Soon", Toast.LENGTH_SHORT).show();
            }
        });

        // About click
        layoutAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAboutDialog();
            }
        });

        // Logout button click
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutDialog();
            }
        });
    }

    private void loadUserProfile() {
        if (userId == -1) {
            Toast.makeText(this, "Error: User not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Get user name from database
        userName = dbHelper.getUserName(userId);

        if (userName == null || userName.isEmpty()) {
            userName = "User";
        }

        // Set user name
        tvUserName.setText(userName);

        // Set user email
        if (userEmail != null && !userEmail.isEmpty()) {
            tvUserEmail.setText(userEmail);
        } else {
            // Try to get email from database if not passed in intent
            userEmail = dbHelper.getUserEmail(userId);
            if (userEmail != null) {
                tvUserEmail.setText(userEmail);
            }
        }
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("About StudyMate")
                .setMessage("StudyMate v1.0\n\nA productivity app to help you manage your tasks and schedule.\n\nDeveloped with ❤️")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    logout();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logout() {
        // Clear SharedPreferences (user session)
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        android.util.Log.d("LOGOUT_DEBUG", "User session cleared");

        // Show logout message
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Navigate back to MainActivity (Login screen)
        Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
        // Clear the entire activity stack so user can't go back
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}