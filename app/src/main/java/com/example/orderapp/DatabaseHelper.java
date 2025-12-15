package com.example.orderapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper  extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "CatGo.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_MENU = "menu";
    private static final String food_id = "id";
    private static final String food_name = "name";
    private static final String food_price = "price";
    private static final String food_img = "imageRes";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_MENU + " (" +
                food_id + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                food_name + " TEXT, " +
                food_price + " INTEGER, " +
                food_img + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MENU);
        onCreate(db);
    }

    // 匯入 CSV（只匯入一次）
    public void importMenuFromCSV(Context context) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_MENU, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        if (count > 0) return; // 已經有資料，不重複匯入

        try {
            InputStream is = context.getAssets().open("menu.csv");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            String line;
            boolean firstLine = true;
            SQLiteDatabase wdb = this.getWritableDatabase();

            while ((line = reader.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; }
                String[] parts = line.split(",");
                String name = parts[0];
                int price = Integer.parseInt(parts[1]);
                String imageName = parts[2];

                ContentValues values = new ContentValues();
                values.put(food_name, name);
                values.put(food_price, price);
                values.put(food_img, imageName);
                wdb.insert(TABLE_MENU, null, values);
            }
            reader.close();
            is.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 讀取所有餐點
    public List<FoodItem> getAllFoodItems(Context context) {
        List<FoodItem> foodList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_MENU, null);

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(food_name));
                int price = cursor.getInt(cursor.getColumnIndexOrThrow(food_price));
                String imageName = cursor.getString(cursor.getColumnIndexOrThrow(food_img));
                int imageResId = context.getResources().getIdentifier(imageName, "mipmap", context.getPackageName());
                foodList.add(new FoodItem(name, price, imageResId));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return foodList;
    }
}
