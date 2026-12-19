package com.example.temizrutin.ui.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.temizrutin.data.local.RoutineProduct;
import com.example.temizrutin.data.repository.ProductRepository;
import com.example.temizrutin.model.AnalysisResult;
import com.example.temizrutin.model.Conflict;
import com.example.temizrutin.model.Product;
import com.example.temizrutin.util.ConflictChecker;
import com.example.temizrutin.util.ConflictRules;
import com.example.temizrutin.util.IngredientAnalyzer;
import com.example.temizrutin.util.PrefsManager;

import java.util.ArrayList;
import java.util.List;

public class DetailViewModel extends AndroidViewModel {

    private final ProductRepository repository;
    private final PrefsManager prefs;
    private final ConflictRules rules;
    private final MutableLiveData<Product> product = new MutableLiveData<>();
    private final LiveData<AnalysisResult> analysis;
    private final LiveData<Boolean> inRoutine;
    private final LiveData<List<Conflict>> conflicts;

    public DetailViewModel(@NonNull Application application) {
        super(application);
        repository = new ProductRepository(application);
        prefs = new PrefsManager(application);
        rules = ConflictRules.get(application);
        analysis = Transformations.switchMap(product, this::analyze);
        inRoutine = Transformations.switchMap(product, this::routineState);
        conflicts = Transformations.switchMap(product, this::conflictsFor);
    }

    public void init(Product p) {
        if (product.getValue() == null) {
            product.setValue(p);
        }
    }

    private LiveData<AnalysisResult> analyze(Product p) {
        return Transformations.map(repository.getSensitiveIngredients(), list ->
                IngredientAnalyzer.analyze(p, list,
                        prefs.isAlcoholWarningOn(),
                        prefs.isFragranceFreeHighlightOn()));
    }

    private LiveData<Boolean> routineState(Product p) {
        return Transformations.map(repository.routineCount(p.barcode),
                count -> count != null && count > 0);
    }

    // Rutin değişirse çakışma listesi otomatik yenilenir
    private LiveData<List<Conflict>> conflictsFor(Product p) {
        return Transformations.map(repository.getRoutine(), list -> {
            List<Product> others = new ArrayList<>();
            for (RoutineProduct e : list) {
                others.add(Product.fromEntity(e));
            }
            return ConflictChecker.checkAgainst(rules, p, others);
        });
    }

    public LiveData<AnalysisResult> getAnalysis() {
        return analysis;
    }

    public LiveData<Boolean> getInRoutine() {
        return inRoutine;
    }

    public LiveData<List<Conflict>> getConflicts() {
        return conflicts;
    }

    public void toggleRoutine() {
        Product p = product.getValue();
        Boolean in = inRoutine.getValue();
        if (p == null) return;
        if (in != null && in) {
            repository.removeFromRoutine(p.barcode);
        } else {
            repository.addToRoutine(p);
        }
    }
}