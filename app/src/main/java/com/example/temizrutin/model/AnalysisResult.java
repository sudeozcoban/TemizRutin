package com.example.temizrutin.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalysisResult {

    // Sıra önemli: büyük olan daha ciddi
    public enum Level { CLEAN, CAUTION, WARNING, UNKNOWN }

    public static class Finding {
        public final Level level;
        public final String text;

        public Finding(Level level, String text) {
            this.level = level;
            this.text = text;
        }
    }

    public Level level = Level.CLEAN;
    public final List<Finding> findings = new ArrayList<>();
    public List<String> ingredients = new ArrayList<>();
    public final Map<String, Level> flagged = new HashMap<>();

    /** Aynı içerik birden fazla sebeple işaretlenirse en ciddi olan kalır. */
    public void flag(String ingredient, Level newLevel) {
        Level old = flagged.get(ingredient);
        if (old == null || newLevel.ordinal() > old.ordinal()) {
            flagged.put(ingredient, newLevel);
        }
    }
}