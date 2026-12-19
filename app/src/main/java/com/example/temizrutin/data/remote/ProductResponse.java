package com.example.temizrutin.data.remote;

import com.google.gson.annotations.SerializedName;

public class ProductResponse {
    @SerializedName("status")
    public int status;          // 1 = bulundu, 0 = bulunamadı

    @SerializedName("product")
    public ProductDto product;
}