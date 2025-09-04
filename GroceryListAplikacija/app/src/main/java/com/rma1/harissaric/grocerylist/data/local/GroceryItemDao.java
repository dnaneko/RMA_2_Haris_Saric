package com.rma1.harissaric.grocerylist.data.local;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface GroceryItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(GroceryItem item);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<GroceryItem> items);

    @Update
    int update(GroceryItem item);

    @Delete
    int delete(GroceryItem item);

    @Query("DELETE FROM grocery_items WHERE id = :id")
    int deleteById(long id);

    @Query("SELECT * FROM grocery_items WHERE user_id = :userId ORDER BY timestamp DESC")
    List<GroceryItem> getAllForUser(String userId);

    @Query("SELECT * FROM grocery_items WHERE user_id = :userId AND (name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%') ORDER BY timestamp DESC")
    List<GroceryItem> search(String userId, String query);

    @Query("UPDATE grocery_items SET is_bought = :bought, timestamp = :timestamp WHERE id = :id")
    int markBought(long id, boolean bought, long timestamp);
}


