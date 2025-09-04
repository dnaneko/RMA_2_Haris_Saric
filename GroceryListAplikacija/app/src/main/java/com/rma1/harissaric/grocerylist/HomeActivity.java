package com.rma1.harissaric.grocerylist;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.rma1.harissaric.grocerylist.adapter.GroceryItemAdapter;
import com.rma1.harissaric.grocerylist.data.local.GroceryItem;
import com.rma1.harissaric.grocerylist.viewmodel.ItemsViewModel;

public class HomeActivity extends AppCompatActivity implements GroceryItemAdapter.OnItemClickListener {

    private ItemsViewModel itemsViewModel;
    private FirebaseUser currentUser;
    private GroceryItemAdapter adapter;
    private RecyclerView recyclerViewRecentItems;
    private TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        itemsViewModel = new ViewModelProvider(this).get(ItemsViewModel.class);
        
        initializeViews();
        setupBottomNavigation();
        setupRecyclerView();
        loadRecentItems();
    }
    
    private void initializeViews() {
        recyclerViewRecentItems = findViewById(R.id.recyclerViewRecentItems);
        tvWelcome = findViewById(R.id.tvWelcome);
        
        // Set welcome message with user's name if available
        if (currentUser != null && currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) {
            tvWelcome.setText("Welcome back, " + currentUser.getDisplayName());
        }
    }
    
    private void setupRecyclerView() {
        adapter = new GroceryItemAdapter();
        adapter.setOnItemClickListener(this);
        
        recyclerViewRecentItems.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewRecentItems.setAdapter(adapter);
    }
    
    private void loadRecentItems() {
        if (currentUser != null) {
            itemsViewModel.loadItems(currentUser.getUid());
            itemsViewModel.getItems().observe(this, this::updateItemsList);
            
            // Observe single item updates to avoid resorting the list
            itemsViewModel.getItemUpdates().observe(this, item -> {
                if (adapter != null) {
                    adapter.updateItem(item);
                }
            });
        }
    }
    
    private void updateItemsList(java.util.List<GroceryItem> items) {
        // Limit to the most recent 5 items
        if (items.size() > 5) {
            adapter.setItems(items.subList(0, 5));
        } else {
            adapter.setItems(items);
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.navigation_home);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            
            if (itemId == R.id.navigation_home) {
                // Already on home
                return true;
            } else if (itemId == R.id.navigation_items) {
                startActivity(new Intent(this, ItemsActivity.class));
                return true;
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            } else if (itemId == R.id.navigation_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            
            return false;
        });
    }
    
    @Override
    public void onItemClick(GroceryItem item) {
        // Navigate to items activity when a recent item is clicked
        startActivity(new Intent(this, ItemsActivity.class));
    }
    
    @Override
    public void onCheckboxChanged(GroceryItem item, boolean isChecked) {
        if (currentUser != null) {
            itemsViewModel.markBought(item.id, isChecked, currentUser.getUid());
        }
    }
}


