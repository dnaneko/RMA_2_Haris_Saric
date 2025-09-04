package com.rma1.harissaric.grocerylist.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long upsert(User user);

    @Query("SELECT * FROM users WHERE user_id = :userId LIMIT 1")
    User getById(String userId);

    @Update
    int update(User user);
}


