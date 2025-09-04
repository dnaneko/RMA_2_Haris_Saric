package com.rma1.harissaric.grocerylist;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.rma1.harissaric.grocerylist.data.Repository;
import com.rma1.harissaric.grocerylist.data.local.GroceryItem;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class RepositoryInstrumentedTest {
    @Test
    public void addEditDeleteSearch_flow() {
        Context context = ApplicationProvider.getApplicationContext();
        Repository repository = new Repository(context);

        GroceryItem item = new GroceryItem();
        item.userId = "testUser";
        item.name = "Milk";
        item.quantity = "2 liters";
        item.category = "Dairy";
        item.isBought = false;
        item.timestamp = System.currentTimeMillis();

        long id = repository.addOrUpdateItem(item);
        Assert.assertTrue(id >= 0);

        List<GroceryItem> all = repository.getAllItems("testUser");
        Assert.assertFalse(all.isEmpty());

        List<GroceryItem> search = repository.searchItems("testUser", "Milk");
        Assert.assertFalse(search.isEmpty());
    }
}


