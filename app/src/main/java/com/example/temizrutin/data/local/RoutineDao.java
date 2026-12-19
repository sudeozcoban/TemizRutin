package com.example.temizrutin.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface RoutineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(RoutineProduct product);

    @Query("DELETE FROM routine_products WHERE barcode = :barcode")
    void deleteByBarcode(String barcode);

    @Query("SELECT * FROM routine_products ORDER BY addedAt DESC")
    LiveData<List<RoutineProduct>> getAll();

    @Query("SELECT COUNT(*) FROM routine_products WHERE barcode = :barcode")
    LiveData<Integer> countByBarcode(String barcode);
}