package com.rma1.harissaric.grocerylist.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.rma1.harissaric.grocerylist.data.Repository;
import com.rma1.harissaric.grocerylist.data.local.GroceryItem;
import com.rma1.harissaric.grocerylist.data.local.User;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileViewModel extends AndroidViewModel {
    private final Repository repository;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<User> userLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    private final MutableLiveData<UserStats> userStatsLiveData = new MutableLiveData<>();

    public static class UserStats {
        public int totalItems;
        public int boughtItems;
    }

    public ProfileViewModel(@NonNull Application application) {
        super(application);
        this.repository = new Repository(application.getApplicationContext());
    }

    public LiveData<User> getUser() {
        return userLiveData;
    }

    public LiveData<String> getError() {
        return errorLiveData;
    }
    
    public LiveData<UserStats> getUserStats() {
        return userStatsLiveData;
    }

    public void setUser(User user) {
        userLiveData.setValue(user);
        loadUserStats(user.userId);
    }

    public void saveUser(User user) {
        try {
            repository.upsertUser(user);
            userLiveData.postValue(user);
        } catch (Exception e) {
            errorLiveData.postValue(e.getMessage());
        }
    }
    
    public void loadUserStats(String userId) {
        ioExecutor.execute(() -> {
            try {
                List<GroceryItem> items = repository.getAllItems(userId);
                UserStats stats = new UserStats();
                stats.totalItems = items.size();
                stats.boughtItems = 0;
                
                for (GroceryItem item : items) {
                    if (item.isBought) {
                        stats.boughtItems++;
                    }
                }
                
                userStatsLiveData.postValue(stats);
            } catch (Exception e) {
                errorLiveData.postValue(e.getMessage());
            }
        });
    }
}


