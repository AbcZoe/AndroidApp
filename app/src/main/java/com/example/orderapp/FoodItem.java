package com.example.orderapp;

public class FoodItem {
    public int food_id;
    public String name;
    public int price;
    public int imageResId;
    public int count;
    public boolean selected;

    public FoodItem(int id,String name, int price, int imageResId) {
        this.food_id = id;
        this.name = name;
        this.price = price;
        this.imageResId = imageResId;
        this.count = 0;
        this.selected = false;
    }
}
