package com.example.temizrutin.data.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.temizrutin.data.local.AppDatabase;
import com.example.temizrutin.data.local.RoutineDao;
import com.example.temizrutin.data.local.RoutineProduct;
import com.example.temizrutin.data.local.SensitiveIngredient;
import com.example.temizrutin.data.local.SensitiveIngredientDao;
import com.example.temizrutin.data.remote.BeautyApiService;
import com.example.temizrutin.data.remote.ProductDto;
import com.example.temizrutin.data.remote.ProductResponse;
import com.example.temizrutin.data.remote.RetrofitClient;
import com.example.temizrutin.data.remote.SearchResponse;
import com.example.temizrutin.model.Product;
import com.example.temizrutin.model.Resource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductRepository {

    private final BeautyApiService api = RetrofitClient.getService();
    private final RoutineDao routineDao;
    private final SensitiveIngredientDao sensitiveDao;

    public ProductRepository(Application app) {
        AppDatabase db = AppDatabase.getInstance(app);
        routineDao = db.routineDao();
        sensitiveDao = db.sensitiveIngredientDao();
    }

    // ---------- API ----------

    /** Sorgu 8-14 haneli rakamsa barkod, değilse ürün adı olarak aranır. */
    public LiveData<Resource<List<Product>>> search(String query) {
        MutableLiveData<Resource<List<Product>>> result = new MutableLiveData<>();

        if (query == null || query.trim().isEmpty()) {
            result.setValue(Resource.success(new ArrayList<>()));
            return result;
        }

        String q = query.trim();
        result.setValue(Resource.loading());

        if (q.matches("\\d{8,14}")) {
            searchByBarcode(q, result);
        } else {
            searchByName(q, result);
        }
        return result;
    }

    private void searchByName(String q, MutableLiveData<Resource<List<Product>>> result) {
        api.searchProducts(q, 1, "process", 1, 24, RetrofitClient.FIELDS)
                .enqueue(new Callback<SearchResponse>() {
                    @Override
                    public void onResponse(Call<SearchResponse> call,
                                           Response<SearchResponse> response) {
                        if (!response.isSuccessful() || response.body() == null) {
                            result.setValue(Resource.error(
                                    "Sunucu hatası (" + response.code() + "). Biraz sonra tekrar deneyin."));
                            return;
                        }
                        List<Product> list = new ArrayList<>();
                        if (response.body().products != null) {
                            for (ProductDto d : response.body().products) {
                                if (d.code != null && !d.code.isEmpty()) {
                                    list.add(Product.fromDto(d));
                                }
                            }
                        }
                        result.setValue(Resource.success(list));
                    }

                    @Override
                    public void onFailure(Call<SearchResponse> call, Throwable t) {
                        result.setValue(Resource.error(errorMessage(t)));
                    }
                });
    }

    private void searchByBarcode(String barcode, MutableLiveData<Resource<List<Product>>> result) {
        api.getProduct(barcode, RetrofitClient.FIELDS)
                .enqueue(new Callback<ProductResponse>() {
                    @Override
                    public void onResponse(Call<ProductResponse> call,
                                           Response<ProductResponse> response) {
                        List<Product> list = new ArrayList<>();
                        // Bulunamayan barkodda sunucu 404 dönebilir; bu hata değil, boş sonuçtur
                        if (response.isSuccessful() && response.body() != null
                                && response.body().status == 1 && response.body().product != null) {
                            ProductDto d = response.body().product;
                            if (d.code == null) d.code = barcode;
                            list.add(Product.fromDto(d));
                            result.setValue(Resource.success(list));
                        } else if (response.code() == 404 || response.isSuccessful()) {
                            result.setValue(Resource.success(list));
                        } else {
                            result.setValue(Resource.error(
                                    "Sunucu hatası (" + response.code() + "). Biraz sonra tekrar deneyin."));
                        }
                    }

                    @Override
                    public void onFailure(Call<ProductResponse> call, Throwable t) {
                        result.setValue(Resource.error(errorMessage(t)));
                    }
                });
    }

    private String errorMessage(Throwable t) {
        if (t instanceof IOException) {
            return "İnternet bağlantısı yok ya da sunucuya ulaşılamıyor.";
        }
        return "Beklenmeyen bir hata oluştu.";
    }

    // ---------- Rutin (Room) ----------

    public LiveData<List<RoutineProduct>> getRoutine() {
        return routineDao.getAll();
    }

    public LiveData<Integer> routineCount(String barcode) {
        return routineDao.countByBarcode(barcode);
    }

    public void addToRoutine(Product product) {
        AppDatabase.databaseExecutor.execute(() -> routineDao.insert(product.toEntity()));
    }

    public void removeFromRoutine(String barcode) {
        AppDatabase.databaseExecutor.execute(() -> routineDao.deleteByBarcode(barcode));
    }

    // ---------- Hassas içerikler (Room) ----------

    public LiveData<List<SensitiveIngredient>> getSensitiveIngredients() {
        return sensitiveDao.getAll();
    }

    public void addSensitiveIngredient(String name) {
        String clean = name.trim().toLowerCase(java.util.Locale.ROOT);
        if (clean.isEmpty()) return;
        AppDatabase.databaseExecutor.execute(() -> {
            SensitiveIngredient s = new SensitiveIngredient();
            s.name = clean;
            sensitiveDao.insert(s);
        });
    }

    public void deleteSensitiveIngredient(long id) {
        AppDatabase.databaseExecutor.execute(() -> sensitiveDao.deleteById(id));
    }
}