package com.example.temizrutin.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "sensitive_ingredients",
        indices = {@Index(value = "name", unique = true)})
public class SensitiveIngredient {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    public String name = "";   // küçük harfe çevrilmiş saklanacak, ör. "parfum"
}