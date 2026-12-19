package com.example.temizrutin.data.remote;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface BeautyApiService {

    @GET("api/v2/product/{barcode}.json")
    Call<ProductResponse> getProduct(
            @Path("barcode") String barcode,
            @Query("fields") String fields);

    @GET("cgi/search.pl")
    Call<SearchResponse> searchProducts(
            @Query("search_terms") String terms,
            @Query("search_simple") int searchSimple,
            @Query("action") String action,
            @Query("json") int json,
            @Query("page_size") int pageSize,
            @Query("fields") String fields);
}