package com.example.temizrutin.model;

import com.example.temizrutin.data.local.RoutineProduct;
import com.example.temizrutin.data.remote.ProductDto;

import java.io.Serializable;

public class Product implements Serializable {
    public String barcode;
    public String name;
    public String brand;
    public String imageUrl;
    public String ingredientsText;

    public boolean hasIngredients() {
        return ingredientsText != null && !ingredientsText.trim().isEmpty();
    }

    public static Product fromDto(ProductDto d) {
        Product p = new Product();
        p.barcode = d.code == null ? "" : d.code;
        p.name = isBlank(d.productName) ? "İsimsiz ürün" : d.productName.trim();
        p.brand = isBlank(d.brands) ? "" : d.brands.trim();
        p.imageUrl = !isBlank(d.imageFrontUrl) ? d.imageFrontUrl : d.imageFrontSmallUrl;
        p.ingredientsText = d.ingredientsText;
        return p;
    }

    public static Product fromEntity(RoutineProduct e) {
        Product p = new Product();
        p.barcode = e.barcode;
        p.name = e.name;
        p.brand = e.brand;
        p.imageUrl = e.imageUrl;
        p.ingredientsText = e.ingredientsText;
        return p;
    }

    public RoutineProduct toEntity() {
        RoutineProduct e = new RoutineProduct();
        e.barcode = barcode;
        e.name = name;
        e.brand = brand;
        e.imageUrl = imageUrl;
        e.ingredientsText = ingredientsText;
        e.addedAt = System.currentTimeMillis();
        return e;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}