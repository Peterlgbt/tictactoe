// src/main/java/com/example/tictactoe/GameDao.java
package com.example.tictactoe;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * DAO：定義資料庫操作
 * Room 會自動生成實作
 */
@Dao
public interface GameDao {

    @Insert
    void insert(GameInfo gameInfo);

    @Query("SELECT * FROM game_history ORDER BY id DESC")
    List<GameInfo> getAllGames();
}