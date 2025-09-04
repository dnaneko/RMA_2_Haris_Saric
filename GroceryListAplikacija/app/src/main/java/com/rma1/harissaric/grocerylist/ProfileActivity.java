package com.rma1.harissaric.grocerylist;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.rma1.harissaric.grocerylist.data.local.User;
import com.rma1.harissaric.grocerylist.viewmodel.ItemsViewModel;
import com.rma1.harissaric.grocerylist.viewmodel.ProfileViewModel;

public class ProfileActivity extends AppCompatActivity {

    private ProfileViewModel profileViewModel;
    private FirebaseUser currentUser;
    private TextView tvName, tvEmail, tvStats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        
        initializeViews();
        setupBottomNavigation();
        loadUserProfile();
    }

    private void initializeViews() {
        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        tvStats = findViewById(R.id.tvStats);
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.navigation_profile);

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
                // Already on profile
                return true;
            } else if (itemId == R.id.navigation_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                finish();
                return true;
            }
            
            return false;
        });
    }

    private void loadUserProfile() {
        if (currentUser != null) {
            // Display basic Firebase user info
            tvName.setText(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "User");
            tvEmail.setText(currentUser.getEmail());
            
            // Try to load additional user data from local database
            User user = new User();
            user.userId = currentUser.getUid();
            user.name = currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "User";
            user.email = currentUser.getEmail();
            user.preferencesJson = "{}";

            tvName.setText(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "User");

            profileViewModel.setUser(user);
            
            // Observe user stats
            profileViewModel.getUserStats().observe(this, stats -> {
                if (stats != null) {
                    tvStats.setText(String.format("Items: %d / Bought: %d", stats.totalItems, stats.boughtItems));
                } else {
                    tvStats.setText("Items: 0 / Bought: 0");
                }
            });
        }
    }
}


