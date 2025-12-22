package com.example.orderapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class StaffActivity extends AppCompatActivity implements RadioGroup.OnCheckedChangeListener {

    private RadioGroup rg_dates;
    private TextView tv_result;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff);

        rg_dates = findViewById(R.id.rg_dates);
        tv_result = findViewById(R.id.tv_result);
        dbHelper = new DatabaseHelper(this);

        rg_dates.setOnCheckedChangeListener(this);
    }

    @Override
    public void onCheckedChanged(RadioGroup group, int checkedId) {
        switch (checkedId) {
            case R.id.rb_today:
                showOrdersByDateRange("today");
                break;
            case R.id.rb_week:
                showOrdersByDateRange("week");
                break;
            case R.id.rb_month:
                showOrdersByDateRange("month");
                break;
        }
    }

    public void showOrdersByDateRange(String range) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
        String startDate;

        switch (range) {
            case "today":
                startDate = sdf.format(cal.getTime());
                break;
            case "week":
                cal.add(Calendar.DAY_OF_MONTH, -7);
                startDate = sdf.format(cal.getTime());
                break;
            case "month":
                cal.add(Calendar.MONTH, -1);
                startDate = sdf.format(cal.getTime());
                break;
            default:
                startDate = "1970/01/01";
        }

        Cursor cursor = db.rawQuery(
                "SELECT oi.food_id AS food_id, oi.food_name AS food_name, SUM(oi.count) AS total_count, " +
                        "SUM(oi.price) AS total_price, m.price AS unit_price " +
                        "FROM orderitem oi " +
                        "LEFT JOIN menu m ON oi.food_id = m.id " +
                        "WHERE substr(oi.order_date,1,10) >= ? " +
                        "GROUP BY oi.food_id, oi.food_name, m.price",
                new String[]{startDate}
        );

        StringBuilder sb = new StringBuilder("單品統計:\n");
        while (cursor.moveToNext()) {
            int foodId = cursor.getInt(cursor.getColumnIndexOrThrow("food_id"));
            String foodName = cursor.getString(cursor.getColumnIndexOrThrow("food_name"));
            int unitPrice = cursor.getInt(cursor.getColumnIndexOrThrow("unit_price"));
            int count = cursor.getInt(cursor.getColumnIndexOrThrow("total_count"));
            int totalPrice = cursor.getInt(cursor.getColumnIndexOrThrow("total_price"));

            sb.append("編號 ").append(foodId)
                    .append(" | ").append(foodName)
                    .append(" (單價 ").append(unitPrice).append(" 元)")
                    .append(" x ").append(count)
                    .append("  共 ").append(totalPrice).append(" 元\n");
        }
        cursor.close();

        sb.append("\n----------------------------------------------------------------------------\n");
        sb.append("訂單詳情:");

        Cursor cursor2 = db.rawQuery(
                "SELECT o.order_id AS order_id, o.username AS username, o.order_date AS order_date, o.total_price AS total_price, " +
                        "oi.food_id AS food_id, oi.food_name AS food_name, oi.count AS unit_count, oi.price AS unit_total_price, " +
                        "m.price AS unit_price " +
                        "FROM orders o " +
                        "LEFT JOIN orderitem oi ON o.order_id = oi.order_id " +
                        "LEFT JOIN menu m ON oi.food_id = m.id " +
                        "WHERE substr(o.order_date,1,10) >= ? " +
                        "ORDER BY o.order_id ASC",
                new String[]{startDate}
        );

        int lastOrderId = -1;
        while (cursor2.moveToNext()) {
            int orderId = cursor2.getInt(cursor2.getColumnIndexOrThrow("order_id"));
            String user = cursor2.getString(cursor2.getColumnIndexOrThrow("username"));
            String date = cursor2.getString(cursor2.getColumnIndexOrThrow("order_date"));
            int total = cursor2.getInt(cursor2.getColumnIndexOrThrow("total_price"));

            if (orderId != lastOrderId) {
                sb.append("\n訂單編號: ").append(orderId).append("\n")
                        .append("使用者: ").append(user).append("\n")
                        .append("日期: ").append(date).append("\n")
                        .append("總金額: ").append(total).append(" 元\n")
                        .append("訂單內容:\n");
                lastOrderId = orderId;
            }

            int foodId = cursor2.getInt(cursor2.getColumnIndexOrThrow("food_id"));
            if (foodId != 0) {
                String foodName = cursor2.getString(cursor2.getColumnIndexOrThrow("food_name"));
                int count = cursor2.getInt(cursor2.getColumnIndexOrThrow("unit_count"));
                int price = cursor2.getInt(cursor2.getColumnIndexOrThrow("unit_total_price"));
                int unitPrice = cursor2.getInt(cursor2.getColumnIndexOrThrow("unit_price"));

                sb.append("    編號 ").append(foodId)
                        .append(" | ").append(foodName)
                        .append(" (單價 ").append(unitPrice).append(" 元)")
                        .append(" x ").append(count)
                        .append(" = ").append(price).append(" 元\n");
            }


        }
        cursor2.close();

        tv_result.setText(sb.toString());
    }

    public void btn_logout2(View view) {
        Intent intent = new Intent(StaffActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
