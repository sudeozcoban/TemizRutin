package com.example.temizrutin.util;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConflictRules {

    public static class Rule {
        public String a;
        public String b;
        public String level;
        public String message;
    }

    public Map<String, List<String>> groups = new HashMap<>();
    public List<Rule> rules = new ArrayList<>();

    private static ConflictRules instance;

    /** Küçük bir dosya olduğu için bir kez okunup bellekte tutulur. */
    public static synchronized ConflictRules get(Context context) {
        if (instance == null) {
            try (InputStreamReader reader = new InputStreamReader(
                    context.getApplicationContext().getAssets().open("conflict_rules.json"),
                    StandardCharsets.UTF_8)) {
                instance = new Gson().fromJson(reader, ConflictRules.class);
            } catch (IOException | JsonParseException e) {
                instance = new ConflictRules();
            }
            if (instance == null) {
                instance = new ConflictRules();
            }
        }
        return instance;
    }
}