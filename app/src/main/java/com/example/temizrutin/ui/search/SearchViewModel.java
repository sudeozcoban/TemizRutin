package com.example.temizrutin.ui.search;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.temizrutin.data.repository.ProductRepository;
import com.example.temizrutin.model.Product;
import com.example.temizrutin.model.Resource;

import java.util.List;

public class SearchViewModel extends AndroidViewModel {

    private final ProductRepository repository;
    private final MutableLiveData<String> query = new MutableLiveData<>();
    private final LiveData<Resource<List<Product>>> results;

    public SearchViewModel(@NonNull Application application) {
        super(application);
        repository = new ProductRepository(application);
        // Sorgu her değiştiğinde (aynı kelime tekrar aransa bile) yeni istek atılır
        results = Transformations.switchMap(query, q -> repository.search(q));
    }

    public LiveData<Resource<List<Product>>> getResults() {
        return results;
    }

    public void search(String text) {
        query.setValue(text);
    }
    public void retry() {
        String q = query.getValue();
        if (q != null) {
            query.setValue(q);
        }
    }
}