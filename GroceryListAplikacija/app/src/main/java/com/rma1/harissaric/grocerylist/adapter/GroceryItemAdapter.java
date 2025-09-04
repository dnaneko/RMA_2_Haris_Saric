package com.rma1.harissaric.grocerylist.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.content.ContextCompat;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.rma1.harissaric.grocerylist.R;
import com.rma1.harissaric.grocerylist.data.local.GroceryItem;

import java.util.ArrayList;
import java.util.List;

public class GroceryItemAdapter extends RecyclerView.Adapter<GroceryItemAdapter.ItemViewHolder> {

    private List<GroceryItem> items = new ArrayList<>();
    private OnItemClickListener listener;
    private Context context;

    public interface OnItemClickListener {
        void onItemClick(GroceryItem item);
        void onCheckboxChanged(GroceryItem item, boolean isChecked);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setItems(List<GroceryItem> items) {
        this.items = items;
        notifyDataSetChanged();
    }
    
    public void updateItem(GroceryItem updatedItem) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id == updatedItem.id) {
                items.set(i, updatedItem);
                notifyItemChanged(i);
                break;
            }
        }
    }

    private int getCategoryColor(String category) {
        if (category == null) return ContextCompat.getColor(context, R.color.category_pantry);
        
        String lowerCategory = category.toLowerCase();
        if (lowerCategory.contains("dairy") || lowerCategory.contains("milk") || lowerCategory.contains("cheese")) {
            return ContextCompat.getColor(context, R.color.category_dairy);
        } else if (lowerCategory.contains("fruit") || lowerCategory.contains("apple") || lowerCategory.contains("banana")) {
            return ContextCompat.getColor(context, R.color.category_fruits);
        } else if (lowerCategory.contains("vegetable") || lowerCategory.contains("carrot") || lowerCategory.contains("lettuce")) {
            return ContextCompat.getColor(context, R.color.category_vegetables);
        } else if (lowerCategory.contains("meat") || lowerCategory.contains("chicken") || lowerCategory.contains("beef")) {
            return ContextCompat.getColor(context, R.color.category_meat);
        } else if (lowerCategory.contains("bakery") || lowerCategory.contains("bread") || lowerCategory.contains("cake")) {
            return ContextCompat.getColor(context, R.color.category_bakery);
        } else {
            return ContextCompat.getColor(context, R.color.category_pantry);
        }
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_grocery, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ItemViewHolder extends RecyclerView.ViewHolder {
        private TextView tvItemName, tvQuantity, tvCategory;
        private MaterialCheckBox checkboxBought;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            checkboxBought = itemView.findViewById(R.id.checkboxBought);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onItemClick(items.get(position));
                }
            });

            checkboxBought.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onCheckboxChanged(items.get(position), isChecked);
                }
            });
        }

        public void bind(GroceryItem item) {
            tvItemName.setText(item.name);
            tvQuantity.setText(item.quantity);
            tvCategory.setText(item.category);
            checkboxBought.setChecked(item.isBought);
            
            // Set category-specific background color
            int categoryColor = getCategoryColor(item.category);
            tvCategory.getBackground().setTint(categoryColor);
        }
    }
}
