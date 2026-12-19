package com.example.temizrutin.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "routine_products",
        indices = {@Index(value = "barcode", unique = true)})
public class RoutineProduct {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String barcode = "";
    public String name;
    public String brand;
    public String imageUrl;
    public String ingredientsText;
    public long addedAt;
}