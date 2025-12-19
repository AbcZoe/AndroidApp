package com.example.orderapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        this.deleteDatabase("CatGo.db");

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
    }

    public void btnLogin(View view) {
        String username = etUsername.getText().toString();
        String password = etPassword.getText().toString();

        DatabaseHelper db = new DatabaseHelper(this);
        if (db.checkUser(username, password)) {
            Intent intent;
            if (username.equals("staff")) {
                intent = new Intent(this, StaffActivity.class);
            } else {
                intent = new Intent(this, MainActivity.class);
            }
            intent.putExtra("username", username);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "帳號或密碼錯誤", Toast.LENGTH_SHORT).show();
        }
    }

    public void btn_register(View view) {
        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);

        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if(username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "請輸入帳號和密碼", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseHelper db = new DatabaseHelper(this);
        if(db.isUserExists(username)) {
            Toast.makeText(this, "此帳號已存在", Toast.LENGTH_SHORT).show();
            return;
        }

        db.insertUser(username, password);
        Toast.makeText(this, "註冊成功！", Toast.LENGTH_SHORT).show();

    }

}
