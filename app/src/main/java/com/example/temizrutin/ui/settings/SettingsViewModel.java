package com.example.temizrutin.ui.settings;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.temizrutin.data.local.SensitiveIngredient;
import com.example.temizrutin.data.repository.ProductRepository;
import com.example.temizrutin.util.PrefsManager;

import java.util.List;

public class SettingsViewModel extends AndroidViewModel {

    private final ProductRepository repository;
    private final PrefsManager prefs;
    private final LiveData<List<SensitiveIngredient>> sensitive;

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        repository = new ProductRepository(application);
        prefs = new PrefsManager(application);
        sensitive = repository.getSensitiveIngredients();
    }

    public LiveData<List<SensitiveIngredient>> getSensitive() {
        return sensitive;
    }

    public void addSensitive(String name) {
        repository.addSensitiveIngredient(name);
    }

    public void deleteSensitive(long id) {
        repository.deleteSensitiveIngredient(id);
    }

    public boolean isAlcoholWarningOn() {
        return prefs.isAlcoholWarningOn();
    }

    public void setAlcoholWarningOn(boolean on) {
        prefs.setAlcoholWarningOn(on);
    }

    public boolean isFragranceFreeHighlightOn() {
        return prefs.isFragranceFreeHighlightOn();
    }

    public void setFragranceFreeHighlightOn(boolean on) {
        prefs.setFragranceFreeHighlightOn(on);
    }
}