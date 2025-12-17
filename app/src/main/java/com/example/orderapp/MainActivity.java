package com.example.orderapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import android.os.Bundle;
import android.view.View;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        this.deleteDatabase("CatGo.db");
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        dbHelper.importMenuFromCSV(this);

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        ViewPager2 viewPager = findViewById(R.id.viewPager);
        viewPager.setAdapter(new ViewPagerAdapter(this));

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

    public void btn_shoppingCar(View view){
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("購物車")
                .setMessage("按鈕已點擊！")
                .setPositiveButton("確定", null)
                .show();
    };

}