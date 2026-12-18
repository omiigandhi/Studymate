package com.example.studymate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private AutoCompleteTextView etEmail;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvSignup;
    private TextView tvForgotPassword;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("StudyMatePrefs", MODE_PRIVATE);

        // Check if user is already logged in
        if (isUserLoggedIn()) {
            // User is already logged in, go directly to Dashboard
            navigateToDashboard();
            return; // Exit onCreate to prevent showing login screen
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize DatabaseHelper
        dbHelper = new DatabaseHelper(this);

        // Find views
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvSignup = findViewById(R.id.tv_signup);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);

        // Login Button Click
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        // Sign Up Click
        tvSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });

        // Forgot Password Click
        tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Forgot Password clicked!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Check if user is already logged in
     * @return true if user session exists, false otherwise
     */
    private boolean isUserLoggedIn() {
        int userId = sharedPreferences.getInt("USER_ID", -1);
        String userEmail = sharedPreferences.getString("USER_EMAIL", null);

        // User is logged in if both USER_ID and USER_EMAIL exist
        return userId != -1 && userEmail != null;
    }

    /**
     * Navigate to Dashboard with saved user data
     */
    private void navigateToDashboard() {
        int userId = sharedPreferences.getInt("USER_ID", -1);
        String userEmail = sharedPreferences.getString("USER_EMAIL", "");

        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("USER_EMAIL", userEmail);
        startActivity(intent);
        finish(); // Close MainActivity
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required.");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required.");
            etPassword.requestFocus();
            return;
        }

        // Debug logging
        android.util.Log.d("LOGIN_DEBUG", "Attempting login with email: " + email);

        try {
            // Authenticate with Database
            String loginResult = dbHelper.checkUserDetailed(email, password);
            android.util.Log.d("LOGIN_DEBUG", "Login result: " + loginResult);

            if (loginResult.equals("success")) {
                // Get the user ID
                int userId = dbHelper.getUserId(email);
                android.util.Log.d("LOGIN_DEBUG", "Retrieved User ID: " + userId);

                if (userId == -1) {
                    Toast.makeText(MainActivity.this, "Error: Could not retrieve user information", Toast.LENGTH_LONG).show();
                    android.util.Log.e("LOGIN_DEBUG", "ERROR: getUserId returned -1 even though login was successful!");
                    return;
                }

                // Save user session in SharedPreferences
                saveUserSession(userId, email);

                // Login successful
                Toast.makeText(MainActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                // Navigate to DashboardActivity with USER_ID
                Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                intent.putExtra("USER_ID", userId);
                intent.putExtra("USER_EMAIL", email);

                android.util.Log.d("LOGIN_DEBUG", "Starting DashboardActivity with USER_ID: " + userId);

                startActivity(intent);
                finish(); // Close MainActivity

            } else if (loginResult.equals("no_user")) {
                Toast.makeText(MainActivity.this, "Account not found. Please sign up first.", Toast.LENGTH_LONG).show();
                android.util.Log.d("LOGIN_DEBUG", "No user found with email: " + email);

            } else if (loginResult.equals("wrong_password")) {
                Toast.makeText(MainActivity.this, "Invalid password.", Toast.LENGTH_LONG).show();
                android.util.Log.d("LOGIN_DEBUG", "Wrong password for email: " + email);

            } else {
                Toast.makeText(MainActivity.this, "Login failed. Please try again.", Toast.LENGTH_LONG).show();
                android.util.Log.e("LOGIN_DEBUG", "Unexpected login result: " + loginResult);
            }

        } catch (Exception e) {
            android.util.Log.e("LOGIN_DEBUG", "Exception during login: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(MainActivity.this, "Error during login: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Save user session to SharedPreferences
     * @param userId User ID
     * @param email User Email
     */
    private void saveUserSession(int userId, String email) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("USER_ID", userId);
        editor.putString("USER_EMAIL", email);
        editor.putBoolean("IS_LOGGED_IN", true);
        editor.apply();

        android.util.Log.d("LOGIN_DEBUG", "User session saved: USER_ID=" + userId + ", EMAIL=" + email);
    }
}