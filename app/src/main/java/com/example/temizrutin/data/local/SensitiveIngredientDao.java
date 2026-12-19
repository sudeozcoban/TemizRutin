package com.example.temizrutin.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SensitiveIngredientDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(SensitiveIngredient ingredient);

    @Query("DELETE FROM sensitive_ingredients WHERE id = :id")
    void deleteById(long id);

    @Query("SELECT * FROM sensitive_ingredients ORDER BY name")
    LiveData<List<SensitiveIngredient>> getAll();
}