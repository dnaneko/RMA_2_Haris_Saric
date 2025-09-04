package com.rma1.harissaric.grocerylist.data;

import android.content.Context;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.rma1.harissaric.grocerylist.data.local.AppDatabase;
import com.rma1.harissaric.grocerylist.data.local.GroceryItem;
import com.rma1.harissaric.grocerylist.data.local.GroceryItemDao;
import com.rma1.harissaric.grocerylist.data.local.User;
import com.rma1.harissaric.grocerylist.data.local.UserDao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;

public class Repository {
    private final GroceryItemDao groceryItemDao;
    private final UserDao userDao;
    private final FirebaseAuth firebaseAuth;
    private final DatabaseReference dbRef;

    public Repository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.groceryItemDao = db.groceryItemDao();
        this.userDao = db.userDao();
        this.firebaseAuth = FirebaseAuth.getInstance();
        this.dbRef = FirebaseDatabase.getInstance().getReference("users");
    }

    public long addOrUpdateItem(GroceryItem item) {
        long id = groceryItemDao.insert(item);
        syncItemToFirebase(item);
        return id;
    }

    public int deleteItem(GroceryItem item) {
        int res = groceryItemDao.delete(item);
        // Optional: delete from Firebase by key mapping
        return res;
    }

    public List<GroceryItem> getAllItems(String userId) {
        return groceryItemDao.getAllForUser(userId);
    }

    public List<GroceryItem> searchItems(String userId, String query) {
        return groceryItemDao.search(userId, query);
    }

    public int markBought(long id, boolean bought, long timestamp) {
        int rows = groceryItemDao.markBought(id, bought, timestamp);
        // Note: caller should fetch item and push update if needed
        return rows;
    }

    public long upsertUser(User user) {
        long res = userDao.upsert(user);
        syncUserToFirebase(user);
        return res;
    }

    private void syncItemToFirebase(GroceryItem item) {
        String uid = item.userId != null ? item.userId : getCurrentUserId();
        if (uid == null) return;
        Map<String, Object> map = new HashMap<>();
        map.put("name", item.name);
        map.put("quantity", item.quantity);
        map.put("category", item.category);
        map.put("isBought", item.isBought);
        map.put("timestamp", item.timestamp);

        // Using local id as key for simplicity; could be replaced with Firebase push keys
        dbRef.child(uid).child("groceryItems").child(String.valueOf(item.id)).setValue(map);
    }

    private void syncUserToFirebase(User user) {
        String uid = user.userId != null ? user.userId : getCurrentUserId();
        if (uid == null) return;
        Map<String, Object> map = new HashMap<>();
        map.put("name", user.name);
        map.put("email", user.email);
        map.put("preferences", user.preferencesJson);
        dbRef.child(uid).child("profile").setValue(map);
    }

    private String getCurrentUserId() {
        return firebaseAuth.getCurrentUser() != null ? firebaseAuth.getCurrentUser().getUid() : null;
    }
}


