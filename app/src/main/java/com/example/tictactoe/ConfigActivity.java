package com.example.tictactoe;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class ConfigActivity extends AppCompatActivity {

    private EditText editCurrentUsername, editCurrentPassword;
    private EditText editNewUsername, editNewPassword;
    private Button btnConfirm;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.config);

        editCurrentUsername = findViewById(R.id.editCurrentUsername);
        editCurrentPassword = findViewById(R.id.editCurrentPassword);
        editNewUsername = findViewById(R.id.editNewUsername);
        editNewPassword = findViewById(R.id.editNewPassword);
        btnConfirm = findViewById(R.id.btnConfirm);

        prefs = getSharedPreferences("login", MODE_PRIVATE);

        btnConfirm.setOnClickListener(v -> validateAndSave());
    }

    private void validateAndSave() {
        String currUser = editCurrentUsername.getText().toString().trim();
        String currPassStr = editCurrentPassword.getText().toString().trim();
        String newUser = editNewUsername.getText().toString().trim();
        String newPassStr = editNewPassword.getText().toString().trim();

        String savedUser = prefs.getString("username", "Tommy");
        int savedPass = prefs.getInt("password", 123456);

        // 檢查現有帳密
        if (currUser.isEmpty() || currPassStr.isEmpty()) {
            showDialog("請輸入現有使用者名稱和密碼！");
            return;
        }

        try {
            int currPass = Integer.parseInt(currPassStr);
            if (!currUser.equals(savedUser) || currPass != savedPass) {
                showDialog("現有使用者名稱/密碼不正確！");
                return;
            }

            // 檢查是否有新資料
            if (newUser.isEmpty() && newPassStr.isEmpty()) {
                showDialog("新使用者名稱/密碼未輸入！數據未更改！");
                return;
            }

            // 儲存新資料
            SharedPreferences.Editor editor = prefs.edit();
            if (!newUser.isEmpty()) editor.putString("username", newUser);
            if (!newPassStr.isEmpty()) editor.putInt("password", Integer.parseInt(newPassStr));
            editor.apply();

            showDialog("新使用者名稱/密碼已確認！資料已更新", true);

        } catch (NumberFormatException e) {
            showDialog("密碼必須是數字！");
        }
    }

    private void showDialog(String message) {
        showDialog(message, false);
    }

    private void showDialog(String message, boolean success) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton("確定", null)
                .create();

        if (success) {
            dialog.show();
            new Handler().postDelayed(() -> {
                dialog.dismiss();
                startActivity(new Intent(ConfigActivity.this, MainActivity.class));
                finish();
            }, 2000);
        } else {
            dialog.show();
        }
    }
}