package com.rma1.harissaric.grocerylist;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class GroceryListApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Apply theme settings from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("GroceryListPrefs", MODE_PRIVATE);
        boolean isDarkTheme = sharedPreferences.getBoolean("dark_theme", false);
        
        if (isDarkTheme) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}