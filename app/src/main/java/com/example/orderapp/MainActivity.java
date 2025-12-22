package com.example.orderapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private List<FoodItem> shoppingCart = new ArrayList<>();
    private String username;
    private ViewPagerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        username = getIntent().getStringExtra("username");

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        dbHelper.importMenuFromCSV(this);

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        ViewPager2 viewPager = findViewById(R.id.viewPager);
        adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);
        viewPager.setOffscreenPageLimit(5);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0: tab.setText("鍋燒"); break;
                        case 1: tab.setText("飯食"); break;
                        case 2: tab.setText("炸物飯盒"); break;
                        case 3: tab.setText("炸物"); break;
                        case 4: tab.setText("水煮餐"); break;
                    }
                }
        ).attach();

    }

    public List<FoodItem> getShoppingCart() {
        return shoppingCart;
    }

    public void btn_shoppingCar(View view){
        if (shoppingCart.isEmpty()) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("購物車")
                    .setMessage("購物車是空的")
                    .setPositiveButton("確定", null)
                    .show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        int total = 0;
        for (FoodItem item : shoppingCart) {
            sb.append(" 編號: ")
                    .append(item.food_id)
                    .append("  ")
                    .append(item.name)
                    .append(" ( ")
                    .append(item.price)
                    .append(" ) ")
                    .append(" x ")
                    .append(item.count)
                    .append(" = ")
                    .append(item.price * item.count)
                    .append(" 元\n");
            total += item.price * item.count;
        }

        sb.append("\n總金額: ").append(total).append(" 元");

        final int totalAmount = total;
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("購物車")
                .setMessage(sb.toString())
                .setPositiveButton("送出", (dialog, which) -> {

                    DatabaseHelper db = new DatabaseHelper(this);
                    String date = getCurrentDateTime();

                    long orderId = db.insertOrder(username, date, totalAmount);

                    for (FoodItem item : shoppingCart) {
                        db.insertOrderItem(orderId, item, date);
                    }

                    shoppingCart.clear();

                    for (MenuFragment fragment : adapter.getFragments()) {
                        fragment.resetUI();
                    }

                    new androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("訂單完成")
                            .setMessage(
                                    "訂單編號：" + orderId +
                                            "\n使用者：" + username +
                                            "\n日期：" + date +
                                            "\n\n總金額：" + totalAmount + " 元"
                            )
                            .setPositiveButton("確定", null)
                            .show();

                })
                .setNegativeButton("取消",null)
                .show();
    };

    private String getCurrentDateTime() {
        java.text.SimpleDateFormat sdf =
                new java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date());
    }

    public void btn_logout(View view) {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

}