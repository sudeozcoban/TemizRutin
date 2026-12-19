package com.example.temizrutin.data.remote;

import com.google.gson.annotations.SerializedName;

public class ProductDto {
    @SerializedName("code")
    public String code;

    @SerializedName("product_name")
    public String productName;

    @SerializedName("brands")
    public String brands;

    @SerializedName("ingredients_text")
    public String ingredientsText;

    @SerializedName("image_front_url")
    public String imageFrontUrl;

    @SerializedName("image_front_small_url")
    public String imageFrontSmallUrl;
}