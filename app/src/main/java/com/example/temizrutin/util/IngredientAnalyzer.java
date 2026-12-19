package com.example.temizrutin.util;

import com.example.temizrutin.data.local.SensitiveIngredient;
import com.example.temizrutin.model.AnalysisResult;
import com.example.temizrutin.model.AnalysisResult.Finding;
import com.example.temizrutin.model.AnalysisResult.Level;
import com.example.temizrutin.model.Product;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class IngredientAnalyzer {

    private static final Pattern FRAGRANCE =
            Pattern.compile("^(parfum|fragrance|aroma|perfume)\\b.*");

    public static AnalysisResult analyze(Product p,
                                         List<SensitiveIngredient> sensitive,
                                         boolean warnAlcohol,
                                         boolean highlightFragranceFree) {
        AnalysisResult r = new AnalysisResult();

        if (!p.hasIngredients()) {
            return unknown(r);
        }
        r.ingredients = parse(p.ingredientsText);
        if (r.ingredients.isEmpty()) {
            return unknown(r);
        }

        boolean fragranceFound = false;

        for (String ing : r.ingredients) {
            if (sensitive != null) {
                for (SensitiveIngredient s : sensitive) {
                    String term = normalize(s.name);
                    if (!term.isEmpty() && ing.contains(term)) {
                        r.flag(ing, Level.WARNING);
                        r.findings.add(new Finding(Level.WARNING,
                                "Hassas olduğunuz içerik: " + s.name + " (" + ing + ")"));
                    }
                }
            }
            if (warnAlcohol && isDryingAlcohol(ing)) {
                r.flag(ing, Level.CAUTION);
                r.findings.add(new Finding(Level.CAUTION, "Alkol içeriyor (" + ing + ")"));
            }
            if (isFragrance(ing)) {
                fragranceFound = true;
                if (highlightFragranceFree) {
                    r.flag(ing, Level.CAUTION);
                    r.findings.add(new Finding(Level.CAUTION, "Parfüm içeriyor (" + ing + ")"));
                }
            }
        }

        for (Finding f : r.findings) {
            if (f.level.ordinal() > r.level.ordinal()) {
                r.level = f.level;
            }
        }

        if (highlightFragranceFree && !fragranceFound) {
            r.findings.add(new Finding(Level.CLEAN, "Parfümsüz görünüyor"));
        }
        if (r.level == Level.CLEAN) {
            r.findings.add(new Finding(Level.CLEAN,
                    "Seçtiğiniz filtrelere göre sorun bulunmadı."));
        }
        return r;
    }

    private static AnalysisResult unknown(AnalysisResult r) {
        r.level = Level.UNKNOWN;
        r.findings.add(new Finding(Level.UNKNOWN,
                "Bu ürün için içerik listesi veritabanında yok; analiz yapılamadı."));
        return r;
    }

    /** İçerik metnini küçük harfli, temiz bir listeye çevirir. */
    public static List<String> parse(String text) {
        String t = normalize(text)
                .replaceAll("^\\s*(ingredients|icindekiler|inci)\\s*:\\s*", "")
                .replace(";", ",")
                .replace("\n", ",")
                .replace("*", "");
        List<String> out = new ArrayList<>();
        for (String part : t.split(",")) {
            String s = part.trim().replaceAll("[.\\s]+$", "");
            if (!s.isEmpty()) {
                out.add(s);
            }
        }
        return out;
    }

    /** Aksanları kaldırır, küçük harfe çevirir (Türkçe İ/ı sorunu olmadan). */
    public static String normalize(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return n.toLowerCase(Locale.ROOT).replace('ı', 'i').trim();
    }

    private static boolean isDryingAlcohol(String ing) {
        return ing.equals("alcohol")
                || ing.startsWith("alcohol denat")
                || ing.startsWith("sd alcohol")
                || ing.equals("denatured alcohol")
                || ing.equals("ethanol")
                || ing.equals("isopropyl alcohol")
                || ing.equals("alcool");
    }

    private static boolean isFragrance(String ing) {
        return FRAGRANCE.matcher(ing).matches();
    }
    public static boolean hasFragrance(List<String> ingredients) {
        for (String ing : ingredients) {
            if (isFragrance(ing)) return true;
        }
        return false;
    }

    public static boolean hasAlcohol(List<String> ingredients) {
        for (String ing : ingredients) {
            if (isDryingAlcohol(ing)) return true;
        }
        return false;
    }
}