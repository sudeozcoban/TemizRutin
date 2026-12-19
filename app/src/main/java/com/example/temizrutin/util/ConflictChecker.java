package com.example.temizrutin.util;

import com.example.temizrutin.model.AnalysisResult.Level;
import com.example.temizrutin.model.Conflict;
import com.example.temizrutin.model.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConflictChecker {

    /** Rutindeki tüm ürün çiftlerini kontrol eder. */
    public static List<Conflict> check(ConflictRules rules, List<Product> products) {
        List<Conflict> out = new ArrayList<>();
        for (int i = 0; i < products.size(); i++) {
            for (int j = i + 1; j < products.size(); j++) {
                out.addAll(checkPair(rules, products.get(i), products.get(j)));
            }
        }
        sortBySeverity(out);
        return out;
    }

    /** Tek bir ürünü rutindeki diğer ürünlerle karşılaştırır (detay ekranı için). */
    public static List<Conflict> checkAgainst(ConflictRules rules, Product p,
                                              List<Product> routine) {
        List<Conflict> out = new ArrayList<>();
        for (Product other : routine) {
            if (other.barcode.equals(p.barcode)) continue;
            out.addAll(checkPair(rules, p, other));
        }
        sortBySeverity(out);
        return out;
    }

    private static List<Conflict> checkPair(ConflictRules rules, Product x, Product y) {
        List<Conflict> out = new ArrayList<>();
        if (!x.hasIngredients() || !y.hasIngredients()) return out;

        List<String> ingX = IngredientAnalyzer.parse(x.ingredientsText);
        List<String> ingY = IngredientAnalyzer.parse(y.ingredientsText);

        for (ConflictRules.Rule rule : rules.rules) {
            List<String> termsA = rules.groups.get(rule.a);
            List<String> termsB = rules.groups.get(rule.b);
            if (termsA == null || termsB == null) continue;

            // x'te A, y'de B var mı? Yoksa tersi?
            Conflict c = match(rule, x, ingX, termsA, y, ingY, termsB);
            if (c == null) {
                c = match(rule, x, ingX, termsB, y, ingY, termsA);
            }
            if (c != null) out.add(c);
        }
        return out;
    }

    private static Conflict match(ConflictRules.Rule rule,
                                  Product x, List<String> ingX, List<String> termsX,
                                  Product y, List<String> ingY, List<String> termsY) {
        String hitX = firstMatch(ingX, termsX);
        String hitY = firstMatch(ingY, termsY);
        if (hitX == null || hitY == null) return null;
        return new Conflict(x, y, hitX, hitY, parseLevel(rule.level), rule.message);
    }

    private static String firstMatch(List<String> ingredients, List<String> terms) {
        for (String ing : ingredients) {
            for (String term : terms) {
                if (ing.contains(IngredientAnalyzer.normalize(term))) {
                    return ing;
                }
            }
        }
        return null;
    }

    private static Level parseLevel(String s) {
        try {
            return Level.valueOf(s);
        } catch (Exception e) {
            return Level.CAUTION;
        }
    }

    private static void sortBySeverity(List<Conflict> list) {
        Collections.sort(list, (a, b) -> b.level.ordinal() - a.level.ordinal());
    }
}