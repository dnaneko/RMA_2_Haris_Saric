package com.rma1.harissaric.grocerylist.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.rma1.harissaric.grocerylist.data.Repository;
import com.rma1.harissaric.grocerylist.data.local.GroceryItem;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ItemsViewModel extends AndroidViewModel {
    private final Repository repository;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<GroceryItem>> itemsLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public ItemsViewModel(@NonNull Application application) {
        super(application);
        this.repository = new Repository(application.getApplicationContext());
    }

    public LiveData<List<GroceryItem>> getItems() {
        return itemsLiveData;
    }

    public LiveData<String> getError() {
        return errorLiveData;
    }

    public void loadItems(String userId) {
        ioExecutor.execute(() -> itemsLiveData.postValue(repository.getAllItems(userId)));
    }

    public void search(String userId, String query) {
        ioExecutor.execute(() -> itemsLiveData.postValue(repository.searchItems(userId, query)));
    }

    public void addOrUpdate(GroceryItem item) {
        ioExecutor.execute(() -> {
            try {
                item.timestamp = System.currentTimeMillis();
                repository.addOrUpdateItem(item);
                itemsLiveData.postValue(repository.getAllItems(item.userId));
            } catch (Exception e) {
                errorLiveData.postValue(e.getMessage());
            }
        });
    }

    // LiveData for single item updates to avoid resorting the list
    private final MutableLiveData<GroceryItem> itemUpdateLiveData = new MutableLiveData<>();
    
    public LiveData<GroceryItem> getItemUpdates() {
        return itemUpdateLiveData;
    }
    
    public void markBought(long id, boolean bought, String userId) {
        ioExecutor.execute(() -> {
            try {
                repository.markBought(id, bought, System.currentTimeMillis());
                
                // Find the item in the current list and update it
                List<GroceryItem> currentItems = itemsLiveData.getValue();
                if (currentItems != null) {
                    for (GroceryItem item : currentItems) {
                        if (item.id == id) {
                            // Update the item in place
                            item.isBought = bought;
                            // Notify about the single item update
                            itemUpdateLiveData.postValue(item);
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                errorLiveData.postValue(e.getMessage());
            }
        });
    }
}


