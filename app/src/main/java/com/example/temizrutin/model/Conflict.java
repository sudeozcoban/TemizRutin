package com.example.temizrutin.model;

import com.example.temizrutin.model.AnalysisResult.Level;

public class Conflict {
    public final Product first;
    public final Product second;
    public final String ingredientFirst;   // first ürününde bulunan içerik
    public final String ingredientSecond;  // second ürününde bulunan içerik
    public final Level level;
    public final String message;

    public Conflict(Product first, Product second, String ingredientFirst,
                    String ingredientSecond, Level level, String message) {
        this.first = first;
        this.second = second;
        this.ingredientFirst = ingredientFirst;
        this.ingredientSecond = ingredientSecond;
        this.level = level;
        this.message = message;
    }
}