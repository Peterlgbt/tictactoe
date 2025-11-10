package com.example.tictactoe;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.room.Room;

import java.util.concurrent.Executors;

/**
 * 主遊戲畫面：井字遊戲 + 輪次管理 + Room ORM 儲存
 */
public class MainActivity extends AppCompatActivity {

    // 遊戲按鈕 3x3
    private Button[][] buttons = new Button[3][3];

    // 遊戲狀態
    private boolean playerXTurn = true;
    private int roundCount = 0;
    private int currentRound = 0;

    // UI
    private TextView statusText;

    // 設定 & 資料庫
    private SharedPreferences prefs;
    private static final String PREF_LOGIN = "login";
    private static final String PREF_ROUND_KEY = "current_round";

    // Room 資料庫
    private AppDatabase db;
    private GameDao gameDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化 UI
        statusText = findViewById(R.id.statusText);

        // 初始化 SharedPreferences
        prefs = getSharedPreferences(PREF_LOGIN, MODE_PRIVATE);

        // 初始化 Room 資料庫（單例）
        db = AppDatabase.getInstance(this);
        gameDao = db.gameDao();

        // 讀取輪次，若無則從 1 開始
        currentRound = prefs.getInt(PREF_ROUND_KEY, 0) + 1;
        updateRound(currentRound);

        // 初始化按鈕
        initButtons();

        // Reset 按鈕
        findViewById(R.id.resetButton).setOnClickListener(v -> resetGame());

        // 設定圖標 → ConfigActivity
        ImageView imgSettings = findViewById(R.id.imgSettings);
        imgSettings.setOnClickListener(v -> startActivity(new Intent(this, ConfigActivity.class)));

        // 初始提示
        updateStatus("Player X's Turn");
    }

    /**
     * 初始化 3x3 按鈕
     */
    private void initButtons() {
        buttons[0][0] = findViewById(R.id.button00);
        buttons[0][1] = findViewById(R.id.button01);
        buttons[0][2] = findViewById(R.id.button02);
        buttons[1][0] = findViewById(R.id.button10);
        buttons[1][1] = findViewById(R.id.button11);
        buttons[1][2] = findViewById(R.id.button12);
        buttons[2][0] = findViewById(R.id.button20);
        buttons[2][1] = findViewById(R.id.button21);
        buttons[2][2] = findViewById(R.id.button22);

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j].setOnClickListener(v -> onButtonClick((Button) v));
            }
        }
    }

    /**
     * 按鈕點擊：放置 X/O，檢查勝負
     */
    private void onButtonClick(Button button) {
        if (!button.getText().toString().isEmpty()) return;

        if (playerXTurn) {
            button.setText("X");
            button.setTextColor(0xFF2196F3);
        } else {
            button.setText("O");
            button.setTextColor(0xFFF44336);
        }

        roundCount++;

        if (checkForWin()) {
            String result = playerXTurn ? "X Wins" : "O Wins";
            updateStatus(result);
            saveGameResult(result);
            disableButtons();
        } else if (roundCount == 9) {
            updateStatus("It's a Draw!");
            saveGameResult("Draw");
        } else {
            playerXTurn = !playerXTurn;
            updateStatus("Player " + (playerXTurn ? "X" : "O") + "'s Turn");
        }
    }

    /**
     * 檢查勝負
     */
    private boolean checkForWin() {
        String[][] field = new String[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                field[i][j] = buttons[i][j].getText().toString();
            }
        }

        // 行
        for (int i = 0; i < 3; i++) {
            if (field[i][0].equals(field[i][1]) && field[i][0].equals(field[i][2]) && !field[i][0].isEmpty()) {
                return true;
            }
        }

        // 列
        for (int i = 0; i < 3; i++) {
            if (field[0][i].equals(field[1][i]) && field[0][i].equals(field[2][i]) && !field[0][i].isEmpty()) {
                return true;
            }
        }

        // 對角線
        if (field[0][0].equals(field[1][1]) && field[0][0].equals(field[2][2]) && !field[0][0].isEmpty()) return true;
        if (field[0][2].equals(field[1][1]) && field[0][2].equals(field[2][0]) && !field[0][2].isEmpty()) return true;

        return false;
    }

    /**
     * 禁用所有按鈕
     */
    private void disableButtons() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j].setEnabled(false);
            }
        }
    }

    /**
     * 使用 Room ORM 儲存遊戲結果（非同步）
     */
    private void saveGameResult(String result) {
        String username = prefs.getString("username", "Guest");
        GameInfo gameInfo = new GameInfo(username, currentRound, result);

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                gameDao.insert(gameInfo);

                // 成功後打印 Logcat
                Log.i("GameDB", "[儲存成功] Round " + gameInfo.roundNumber +
                        " | " + gameInfo.username +
                        " | " + gameInfo.result +
                        " | " + gameInfo.timestamp);

            } catch (Exception e) {
                // 失敗都打印
                Log.e("GameDB", "[儲存失敗] " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    /**
     * 重置遊戲，進入下一輪
     */
    private void resetGame() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j].setText("");
                buttons[i][j].setEnabled(true);
            }
        }

        playerXTurn = true;
        roundCount = 0;
        currentRound++;
        updateRound(currentRound);
        updateStatus("Player X's Turn");
    }

    /**
     * 更新狀態文字（含輪次）
     */
    private void updateStatus(String message) {
        statusText.setText("Round " + currentRound + " | " + message);
    }

    /**
     * 更新輪次到 SharedPreferences
     */
    private void updateRound(int round) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(PREF_ROUND_KEY, round);
        editor.apply();
    }
}