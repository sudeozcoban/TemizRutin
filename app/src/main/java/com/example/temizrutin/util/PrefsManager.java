package com.example.temizrutin.util;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsManager {

    private static final String FILE = "temizrutin_prefs";
    private static final String KEY_ALCOHOL = "warn_alcohol";
    private static final String KEY_FRAGRANCE_FREE = "highlight_fragrance_free";

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public boolean isAlcoholWarningOn() {
        return prefs.getBoolean(KEY_ALCOHOL, true);
    }

    public void setAlcoholWarningOn(boolean on) {
        prefs.edit().putBoolean(KEY_ALCOHOL, on).apply();
    }

    public boolean isFragranceFreeHighlightOn() {
        return prefs.getBoolean(KEY_FRAGRANCE_FREE, true);
    }

    public void setFragranceFreeHighlightOn(boolean on) {
        prefs.edit().putBoolean(KEY_FRAGRANCE_FREE, on).apply();
    }
}