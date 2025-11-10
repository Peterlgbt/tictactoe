package com.example.tictactoe;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText editUsername, editPassword;
    private Button btnEnter;
    private SharedPreferences prefs;
    private static final String PREF_NAME = "login";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);

        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        btnEnter = findViewById(R.id.btnEnter);

        // 初始化 SharedPreferences 並設定預設值
        prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // 預設使用者名稱 (String): "Tommy"
        if (!prefs.contains("username")) {
            editor.putString("username", "Tommy");
        }

        // 預設密碼 (Integer): 1234
        if (!prefs.contains("password")) {
            editor.putInt("password", 123456);
        }
        editor.apply();

        btnEnter.setOnClickListener(v -> checkLogin());
    }

    private void checkLogin() {
        String inputUsername = editUsername.getText().toString().trim();
        String inputPasswordStr = editPassword.getText().toString().trim();

        String savedUsername = prefs.getString("username", "Tommy");
        int savedPassword = prefs.getInt("password", 1234);

        if (inputUsername.isEmpty() || inputPasswordStr.isEmpty()) {
            showErrorDialog("請輸入使用者名稱和密碼！");
            return;
        }

        try {
            int inputPassword = Integer.parseInt(inputPasswordStr);

            if (inputUsername.equals(savedUsername) && inputPassword == savedPassword) {
                // 登入成功，跳轉到 MainActivity
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // 關閉登入頁
            } else {
                showErrorDialog("您的資料不正確！請重新輸入");
            }
        } catch (NumberFormatException e) {
            showErrorDialog("密碼必須是數字！");
        }
    }

    private void showErrorDialog(String message) {
        new AlertDialog.Builder(this)
                .setTitle("登入失敗")
                .setMessage(message)
                .setPositiveButton("確定", null)
                .show();
    }
}