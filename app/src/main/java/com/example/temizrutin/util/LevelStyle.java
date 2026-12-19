package com.example.temizrutin.util;

import com.example.temizrutin.R;
import com.example.temizrutin.model.AnalysisResult.Level;

public class LevelStyle {

    public static int bg(Level l) {
        switch (l) {
            case CLEAN: return R.color.verdict_clean_bg;
            case CAUTION: return R.color.verdict_caution_bg;
            case WARNING: return R.color.verdict_warning_bg;
            default: return R.color.verdict_unknown_bg;
        }
    }

    public static int fg(Level l) {
        switch (l) {
            case CLEAN: return R.color.verdict_clean_fg;
            case CAUTION: return R.color.verdict_caution_fg;
            case WARNING: return R.color.verdict_warning_fg;
            default: return R.color.verdict_unknown_fg;
        }
    }
}