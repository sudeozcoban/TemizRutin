package com.example.temizrutin.ui.routine;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.Transformations;

import com.example.temizrutin.data.local.RoutineProduct;
import com.example.temizrutin.data.repository.ProductRepository;
import com.example.temizrutin.model.Conflict;
import com.example.temizrutin.model.Product;
import com.example.temizrutin.util.ConflictChecker;
import com.example.temizrutin.util.ConflictRules;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RoutineViewModel extends AndroidViewModel {

    private final ProductRepository repository;
    private final ConflictRules rules;
    private final LiveData<List<Product>> products;
    private final MediatorLiveData<List<Conflict>> conflicts = new MediatorLiveData<>();
    private final ExecutorService conflictExecutor = Executors.newSingleThreadExecutor();
    private long conflictGeneration = 0L;

    public RoutineViewModel(@NonNull Application application) {
        super(application);
        repository = new ProductRepository(application);
        rules = ConflictRules.get(application);

        products = Transformations.map(repository.getRoutine(), list -> {
            List<Product> result = new ArrayList<>();
            if (list != null) {
                for (RoutineProduct e : list) {
                    result.add(Product.fromEntity(e));
                }
            }
            return result;
        });

        conflicts.addSource(products, list -> {
            final long gen = ++conflictGeneration;
            final List<Product> snapshot = list == null ? new ArrayList<>() : new ArrayList<>(list);
            conflictExecutor.execute(() -> {
                List<Conflict> computed = ConflictChecker.check(rules, snapshot);
                if (gen == conflictGeneration) {
                    conflicts.postValue(computed);
                }
            });
        });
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

    @Override
    protected void onCleared() {
        super.onCleared();
        conflictExecutor.shutdownNow();
    }
}
