package com.example.temizrutin.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.temizrutin.R;
import com.example.temizrutin.databinding.ItemProductBinding;
import com.example.temizrutin.model.Product;
import com.example.temizrutin.util.IngredientAnalyzer;
import com.example.temizrutin.util.PrefsManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ProductAdapter extends ListAdapter<Product, ProductAdapter.ViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    private static final DiffUtil.ItemCallback<Product> DIFF = new DiffUtil.ItemCallback<Product>() {
        @Override
        public boolean areItemsTheSame(@NonNull Product a, @NonNull Product b) {
            return Objects.equals(a.barcode, b.barcode);
        }

        @Override
        public boolean areContentsTheSame(@NonNull Product a, @NonNull Product b) {
            return Objects.equals(a.name, b.name)
                    && Objects.equals(a.brand, b.brand)
                    && Objects.equals(a.imageUrl, b.imageUrl)
                    && Objects.equals(a.ingredientsText, b.ingredientsText);
        }
    };

    private final OnProductClickListener listener;

    public ProductAdapter(OnProductClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding b = ItemProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(b, new PrefsManager(parent.getContext()));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemProductBinding binding;
        private final PrefsManager prefs;

        ViewHolder(ItemProductBinding binding, PrefsManager prefs) {
            super(binding.getRoot());
            this.binding = binding;
            this.prefs = prefs;
        }

        void bind(Product p) {
            binding.productName.setText(p.name);

            boolean hasBrand = p.brand != null && !p.brand.isEmpty();
            binding.productBrand.setText(hasBrand ? p.brand : "");
            binding.productBrand.setVisibility(hasBrand ? View.VISIBLE : View.GONE);

            binding.ingredientBadge.setText(badgeText(p));

            Glide.with(binding.productImage)
                    .load(p.imageUrl)
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .fallback(R.drawable.ic_image_placeholder)
                    .into(binding.productImage);

            binding.getRoot().setOnClickListener(v -> listener.onProductClick(p));
        }

        // Kişisel filtre ayarlarına göre satırın altındaki etiketi üretir
        private String badgeText(Product p) {
            if (!p.hasIngredients()) {
                return "İçerik bilgisi yok";
            }
            List<String> ingredients = IngredientAnalyzer.parse(p.ingredientsText);
            List<String> tags = new ArrayList<>();
            if (prefs.isFragranceFreeHighlightOn() && !IngredientAnalyzer.hasFragrance(ingredients)) {
                tags.add("✓ Parfümsüz");
            }
            if (prefs.isAlcoholWarningOn() && IngredientAnalyzer.hasAlcohol(ingredients)) {
                tags.add("⚠ Alkol içerir");
            }
            return tags.isEmpty() ? "İçerik listesi var" : String.join("  ·  ", tags);
        }
    }
}