package com.example.orderapp;

public class FoodItem {
    public String name;
    public int price;
    public int imageResId;
    public int count;   // 點餐數量
    public boolean selected; // 是否勾選

    public FoodItem(String name, int price, int imageResId) {
        this.name = name;
        this.price = price;
        this.imageResId = imageResId;
        this.count = 0;
        this.selected = false;
    }
}
