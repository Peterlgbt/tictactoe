// src/main/java/com/example/tictactoe/GameInfo.java
package com.example.tictactoe;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * ORM Entity：對應 SQLite 資料表 "game_history"
 * 使用 Room 注解自動映射
 */
@Entity(tableName = "game_history")
public class GameInfo {
    @PrimaryKey(autoGenerate = true)
    public int id;  // public！

    @ColumnInfo(name = "username")
    public String username;  // public！

    @ColumnInfo(name = "round_number")
    public int roundNumber;  // public！

    @ColumnInfo(name = "result")
    public String result;  // public！

    @ColumnInfo(name = "timestamp")
    public String timestamp;  // public！

    public GameInfo(String username, int roundNumber, String result) {
        this.username = username;
        this.roundNumber = roundNumber;
        this.result = result;
        this.timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());
    }
}