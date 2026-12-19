package com.example.temizrutin.data.remote;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SearchResponse {
    @SerializedName("count")
    public int count;

    @SerializedName("products")
    public List<ProductDto> products;
}