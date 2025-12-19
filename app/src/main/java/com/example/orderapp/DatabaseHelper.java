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
    private static final String TABLE_Orders = "orders";
    private static final String TABLE_OrderItem = "orderitem";

    private static final String TABLE_Users = "users";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createMenu = "CREATE TABLE " + TABLE_MENU + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "price INTEGER," +
                "imageRes TEXT," +
                "category TEXT)";
        db.execSQL(createMenu);

        String createUsers = "CREATE TABLE users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT UNIQUE," +
                "password TEXT)";
        db.execSQL(createUsers);

        ContentValues cv = new ContentValues();
        cv.put("username", "staff");
        cv.put("password", "123456"); // 可換成安全密碼
        db.insert("users", null, cv);

        String createOrders = "CREATE TABLE orders (" +
                "order_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "username TEXT," +
                "order_date TEXT," +
                "total_price INTEGER)";
        db.execSQL(createOrders);

        String createOrderItem = "CREATE TABLE orderitem (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "order_id INTEGER," +
                "food_id INTEGER," +
                "food_name TEXT," +
                "price INTEGER," +
                "count INTEGER," +
                "order_date TEXT)";
        db.execSQL(createOrderItem);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MENU);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_Orders);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OrderItem);
        onCreate(db);
    }


    public void importMenuFromCSV(Context context) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_MENU, null);
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        if (count > 0) return; // 已有資料就跳過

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
                String category = parts[3];

                ContentValues values = new ContentValues();
                values.put("name", name);
                values.put("price", price);
                values.put("imageRes", imageName);
                values.put("category", category);
                wdb.insert(TABLE_MENU, null, values);
            }
            reader.close();
            is.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<FoodItem> getFoodItemsByCategory(Context context, String category) {
        List<FoodItem> foodList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MENU + " WHERE category = ?",
                new String[]{category}
        );

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));
                String imageName = cursor.getString(cursor.getColumnIndexOrThrow("imageRes"));
                int imageResId = context.getResources()
                        .getIdentifier(imageName, "mipmap", context.getPackageName());
                foodList.add(new FoodItem(id, name, price, imageResId));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return foodList;
    }

    public long insertOrder(String username, String date, int totalPrice) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("order_date", date);
        values.put("total_price", totalPrice);
        return db.insert(TABLE_Orders, null, values);
    }

    public void insertOrderItem(long orderId, FoodItem item, String date) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("order_id", orderId);
        values.put("food_id", item.food_id);
        values.put("food_name", item.name);
        values.put("price", item.price * item.count);
        values.put("count", item.count);
        values.put("order_date", date);

        db.insert(TABLE_OrderItem, null, values);
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE username=? AND password=?",
                new String[]{username, password}
        );
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public long addUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        return db.insert("users", null, values);
    }

    public boolean isUserExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE username = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public void insertUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        db.insert("users", null, values);
    }

}
