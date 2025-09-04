package com.rma1.harissaric.grocerylist;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.rma1.harissaric.grocerylist.viewmodel.AuthViewModel;

public class SettingsActivity extends AppCompatActivity {

    private FirebaseUser currentUser;
    private MaterialSwitch switchTheme, switchNotifications;
    private MaterialButton btnLogout;
    private AutoCompleteTextView spinnerLanguage;
    private SharedPreferences sharedPreferences;
    private AuthViewModel authViewModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        authViewModel.getCurrentUser().observe(this, user -> {
            if (user == null) {
                // User is logged out → redirect to login
                Intent intent = new Intent(SettingsActivity.this, AuthActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        sharedPreferences = getSharedPreferences("GroceryListPrefs", MODE_PRIVATE);
        
        initializeViews();
        setupBottomNavigation();
        loadSettings();
        setupListeners();
    }

    private void initializeViews() {
        switchTheme = findViewById(R.id.switchTheme);
        switchNotifications = findViewById(R.id.switchNotifications);
        spinnerLanguage = findViewById(R.id.spinnerLanguage);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.navigation_settings);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_items) {
                startActivity(new Intent(this, ItemsActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_settings) {
                // Already on settings
                return true;
            }
            
            return false;
        });
    }

    private void loadSettings() {
        // Load theme preference
        boolean isDarkTheme = sharedPreferences.getBoolean("dark_theme", false);
        switchTheme.setChecked(isDarkTheme);
        
        // Load notification preference
        boolean notificationsEnabled = sharedPreferences.getBoolean("notifications", true);
        switchNotifications.setChecked(notificationsEnabled);
        
        // Setup language spinner
        String[] languages = {"English", "Spanish", "French", "German"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, languages);
        spinnerLanguage.setAdapter(adapter);
        
        String currentLanguage = sharedPreferences.getString("language", "English");
        spinnerLanguage.setText(currentLanguage, false);
    }

    private void setupListeners() {
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            sharedPreferences.edit().putBoolean("dark_theme", isChecked).apply();
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean("notifications", isChecked).apply();
            Toast.makeText(this, 
                isChecked ? "Notifications enabled" : "Notifications disabled", 
                Toast.LENGTH_SHORT).show();
        });

        spinnerLanguage.setOnItemClickListener((parent, view, position, id) -> {
            String selectedLanguage = (String) parent.getItemAtPosition(position);
            sharedPreferences.edit().putString("language", selectedLanguage).apply();
            Toast.makeText(this, "Language changed to " + selectedLanguage, Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> {
            authViewModel.logout();
            Toast.makeText(SettingsActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        });

    }
}


