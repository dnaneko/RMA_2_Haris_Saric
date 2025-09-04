package com.rma1.harissaric.grocerylist.data.local;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "grocery_items",
        indices = {
                @Index(value = {"user_id"}),
                @Index(value = {"name"})
        }
)
public class GroceryItem {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "user_id")
    public String userId;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "quantity")
    public String quantity;

    @ColumnInfo(name = "category")
    public String category;

    @ColumnInfo(name = "is_bought")
    public boolean isBought;

    @ColumnInfo(name = "timestamp")
    public long timestamp;
}


