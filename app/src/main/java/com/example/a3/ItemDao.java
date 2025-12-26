package com.example.a3;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ItemDao {

    @Insert
    void insert(ItemEntity item);

    @Query("SELECT * FROM items")
    List<ItemEntity> getAll();
}