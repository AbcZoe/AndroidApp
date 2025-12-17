package com.example.orderapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    private List<FoodItem> foodList;
    private List<FoodItem> shoppingCart;

    public MenuAdapter(List<FoodItem> foodList, List<FoodItem> shoppingCart) {
        this.foodList = foodList;
        this.shoppingCart = shoppingCart;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.menu_layout, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        FoodItem item = foodList.get(position);

        holder.foodCheck.setText(item.name);
        holder.foodPrice.setText(item.price + "元");
        holder.foodImage.setImageResource(item.imageResId);
        holder.foodCount.setText(String.valueOf(item.count));

        holder.foodCheck.setOnCheckedChangeListener(null);
        holder.foodCheck.setChecked(item.selected);
        holder.foodCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
            item.selected = isChecked;
            // 如果取消勾選，從購物車移除
            if (!isChecked) {
                shoppingCart.removeIf(cartItem -> cartItem.food_id == item.food_id);
            } else if (item.count > 0 && !shoppingCart.contains(item)) {
                shoppingCart.add(item);
            }
        });

        holder.btnAdd.setOnClickListener(v -> {
            item.count++;
            holder.foodCount.setText(String.valueOf(item.count));
            if (item.count > 0 && item.selected) {
                // 檢查購物車是否已有這個餐點
                boolean exists = false;
                for (FoodItem cartItem : shoppingCart) {
                    if (cartItem.food_id == item.food_id) {
                        cartItem.count = item.count; // 更新數量
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    shoppingCart.add(item); // 新增餐點
                }

            }

        });

        holder.btnLess.setOnClickListener(v -> {
            if (item.count > 0) {
                item.count--;
                holder.foodCount.setText(String.valueOf(item.count));

                if (item.count == 0 || !item.selected) {
                    shoppingCart.removeIf(cartItem -> cartItem.food_id == item.food_id);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        ImageView foodImage;
        CheckBox foodCheck;
        TextView foodName, foodPrice, foodCount;
        Button btnAdd, btnLess;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            foodImage = itemView.findViewById(R.id.C5B1G0008_iv);
            foodCheck = itemView.findViewById(R.id.C5B1G0008_chk);
            foodPrice = itemView.findViewById(R.id.C5B1G0008_tv_price);
            foodCount = itemView.findViewById(R.id.C5B1G0008_tv_count);
            btnAdd = itemView.findViewById(R.id.C5B1G0008_btnAdd);
            btnLess = itemView.findViewById(R.id.C5B1G0008_btnLess);
        }
    }
}
