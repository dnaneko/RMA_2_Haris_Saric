package com.rma1.harissaric.grocerylist;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.rma1.harissaric.grocerylist.adapter.GroceryItemAdapter;
import com.rma1.harissaric.grocerylist.data.local.GroceryItem;
import com.rma1.harissaric.grocerylist.viewmodel.ItemsViewModel;

import java.util.List;

public class ItemsActivity extends AppCompatActivity implements GroceryItemAdapter.OnItemClickListener {

    private ItemsViewModel itemsViewModel;
    private FirebaseUser currentUser;
    private GroceryItemAdapter adapter;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_items);

        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        itemsViewModel = new ViewModelProvider(this).get(ItemsViewModel.class);
        
        initializeViews();
        setupBottomNavigation();
        setupAddItemButton();
        setupRecyclerView();
        loadItems();
        observeViewModel();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerView);
        
        // Setup search functionality
        EditText searchInput = findViewById(R.id.search);
        searchInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Perform search as user types
                performSearch(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                // Not needed
            }
        });
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.navigation_items);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            
            if (itemId == R.id.navigation_home) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_items) {
                // Already on items
                return true;
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                finish();
                return true;
            } else if (itemId == R.id.navigation_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                finish();
                return true;
            }
            
            return false;
        });
    }

    private void setupRecyclerView() {
        adapter = new GroceryItemAdapter();
        adapter.setOnItemClickListener(this);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupAddItemButton() {
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> showAddItemDialog());
    }

    private void showAddItemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_item, null);
        builder.setView(dialogView);

        EditText etItemName = dialogView.findViewById(R.id.etItemName);
        EditText etQuantity = dialogView.findViewById(R.id.etQuantity);
        EditText etCategory = dialogView.findViewById(R.id.etCategory);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnAdd = dialogView.findViewById(R.id.btnAdd);

        AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnAdd.setOnClickListener(v -> {
            String name = etItemName.getText().toString().trim();
            String quantity = etQuantity.getText().toString().trim();
            String category = etCategory.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                etItemName.setError("Item name is required");
                return;
            }
            if (TextUtils.isEmpty(quantity)) {
                etQuantity.setError("Quantity is required");
                return;
            }
            if (TextUtils.isEmpty(category)) {
                etCategory.setError("Category is required");
                return;
            }

            GroceryItem newItem = new GroceryItem();
            newItem.userId = currentUser.getUid();
            newItem.name = name;
            newItem.quantity = quantity;
            newItem.category = category;
            newItem.isBought = false;
            newItem.timestamp = System.currentTimeMillis();

            itemsViewModel.addOrUpdate(newItem);
            dialog.dismiss();
            Toast.makeText(this, "Item added successfully", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    private void loadItems() {
        if (currentUser != null) {
            itemsViewModel.loadItems(currentUser.getUid());
        }
    }
    
    private void performSearch(String query) {
        if (currentUser != null) {
            if (query.isEmpty()) {
                // If search is empty, load all items
                itemsViewModel.loadItems(currentUser.getUid());
            } else {
                // Otherwise, perform search
                itemsViewModel.search(currentUser.getUid(), query);
            }
        }
    }

    private void observeViewModel() {
        itemsViewModel.getItems().observe(this, this::updateItemsList);
        
        // Observe single item updates to avoid resorting the list
        itemsViewModel.getItemUpdates().observe(this, item -> {
            if (adapter != null) {
                adapter.updateItem(item);
            }
        });
        
        itemsViewModel.getError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateItemsList(List<GroceryItem> items) {
        adapter.setItems(items);
    }

    @Override
    public void onItemClick(GroceryItem item) {
        // TODO: Implement edit item functionality
        Toast.makeText(this, "Edit: " + item.name, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onCheckboxChanged(GroceryItem item, boolean isChecked) {
        if (currentUser != null) {
            itemsViewModel.markBought(item.id, isChecked, currentUser.getUid());
        }
    }
}


