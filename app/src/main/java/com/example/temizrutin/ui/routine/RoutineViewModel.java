package com.example.temizrutin.ui.routine;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.example.temizrutin.data.local.RoutineProduct;
import com.example.temizrutin.data.repository.ProductRepository;
import com.example.temizrutin.model.Conflict;
import com.example.temizrutin.model.Product;
import com.example.temizrutin.util.ConflictChecker;
import com.example.temizrutin.util.ConflictRules;

import java.util.ArrayList;
import java.util.List;

public class RoutineViewModel extends AndroidViewModel {

    private final ProductRepository repository;
    private final ConflictRules rules;
    private final LiveData<List<Product>> products;
    private final LiveData<List<Conflict>> conflicts;

    public RoutineViewModel(@NonNull Application application) {
        super(application);
        repository = new ProductRepository(application);
        rules = ConflictRules.get(application);

        products = Transformations.map(repository.getRoutine(), list -> {
            List<Product> result = new ArrayList<>();
            for (RoutineProduct e : list) {
                result.add(Product.fromEntity(e));
            }
            return result;
        });
        conflicts = Transformations.map(products,
                list -> ConflictChecker.check(rules, list));
    }

    public LiveData<List<Product>> getProducts() {
        return products;
    }

    public LiveData<List<Conflict>> getConflicts() {
        return conflicts;
    }

    public void remove(Product p) {
        repository.removeFromRoutine(p.barcode);
    }

    public void restore(Product p) {
        repository.addToRoutine(p);
    }
}