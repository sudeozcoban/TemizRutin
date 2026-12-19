package com.example.temizrutin.ui.detail;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.temizrutin.R;
import com.example.temizrutin.databinding.ActivityDetailBinding;
import com.example.temizrutin.model.AnalysisResult;
import com.example.temizrutin.model.AnalysisResult.Finding;
import com.example.temizrutin.model.AnalysisResult.Level;
import com.example.temizrutin.model.Conflict;
import com.example.temizrutin.model.Product;
import com.google.android.material.chip.Chip;

import java.util.List;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT = "product";

    private ActivityDetailBinding binding;
    private DetailViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        Product product = IntentCompat.getSerializableExtra(
                getIntent(), EXTRA_PRODUCT, Product.class);
        if (product == null) {
            finish();
            return;
        }

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.name.setText(product.name);
        boolean hasBrand = product.brand != null && !product.brand.isEmpty();
        binding.brand.setText(product.brand);
        binding.brand.setVisibility(hasBrand ? View.VISIBLE : View.GONE);
        Glide.with(this)
                .load(product.imageUrl)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .fallback(R.drawable.ic_image_placeholder)
                .into(binding.image);

        viewModel = new ViewModelProvider(this).get(DetailViewModel.class);
        viewModel.init(product);
        viewModel.getAnalysis().observe(this, this::showAnalysis);
        viewModel.getConflicts().observe(this, this::showConflicts);
        viewModel.getInRoutine().observe(this, inRoutine ->
                binding.routineButton.setText(Boolean.TRUE.equals(inRoutine)
                        ? "Rutinimden çıkar" : "Rutinime ekle"));
        binding.routineButton.setOnClickListener(v -> viewModel.toggleRoutine());
    }

    private void showAnalysis(AnalysisResult r) {
        // Özet kartı
        binding.verdictCard.setCardBackgroundColor(color(bgRes(r.level)));
        binding.verdictTitle.setTextColor(color(fgRes(r.level)));
        binding.verdictTitle.setText(titleFor(r.level));

        binding.findingsContainer.removeAllViews();
        for (Finding f : r.findings) {
            TextView tv = new TextView(this);
            tv.setText(symbol(f.level) + " " + f.text);
            tv.setTextColor(color(fgRes(r.level)));
            tv.setTextSize(15);
            tv.setPadding(0, 4, 0, 4);
            binding.findingsContainer.addView(tv);
        }

        // İçerik çipleri
        binding.ingredientChips.removeAllViews();
        boolean hasList = !r.ingredients.isEmpty();
        binding.ingredientsHeader.setVisibility(hasList ? View.VISIBLE : View.GONE);
        for (String ing : r.ingredients) {
            Chip chip = new Chip(this);
            chip.setText(Character.toUpperCase(ing.charAt(0)) + ing.substring(1));
            chip.setClickable(false);
            chip.setCheckable(false);
            Level flag = r.flagged.get(ing);
            if (flag != null) {
                chip.setChipBackgroundColor(ColorStateList.valueOf(color(bgRes(flag))));
                chip.setTextColor(color(fgRes(flag)));
                chip.setChipStrokeWidth(0);
            }
            binding.ingredientChips.addView(chip);
        }
    }

    private void showConflicts(List<Conflict> list) {
        if (list == null || list.isEmpty()) {
            binding.conflictCard.setVisibility(View.GONE);
            return;
        }
        Level top = list.get(0).level;
        binding.conflictCard.setCardBackgroundColor(color(bgRes(top)));
        binding.conflictTitle.setTextColor(color(fgRes(top)));
        binding.conflictTitle.setText("Rutinimle olası çakışma (" + list.size() + ")");

        binding.conflictContainer.removeAllViews();
        for (Conflict c : list) {
            TextView tv = new TextView(this);
            tv.setText("⚠ " + c.second.name + "\n" + c.message
                    + " (" + c.ingredientFirst + " + " + c.ingredientSecond + ")");
            tv.setTextColor(color(fgRes(top)));
            tv.setTextSize(14);
            tv.setPadding(0, 6, 0, 6);
            binding.conflictContainer.addView(tv);
        }
        binding.conflictCard.setVisibility(View.VISIBLE);
    }

    private int color(int res) {
        return ContextCompat.getColor(this, res);
    }

    private int bgRes(Level l) {
        switch (l) {
            case CLEAN: return R.color.verdict_clean_bg;
            case CAUTION: return R.color.verdict_caution_bg;
            case WARNING: return R.color.verdict_warning_bg;
            default: return R.color.verdict_unknown_bg;
        }
    }

    private int fgRes(Level l) {
        switch (l) {
            case CLEAN: return R.color.verdict_clean_fg;
            case CAUTION: return R.color.verdict_caution_fg;
            case WARNING: return R.color.verdict_warning_fg;
            default: return R.color.verdict_unknown_fg;
        }
    }

    private String titleFor(Level l) {
        switch (l) {
            case CLEAN: return "Temiz görünüyor";
            case CAUTION: return "Dikkat";
            case WARNING: return "Uyarı";
            default: return "Analiz yapılamadı";
        }
    }

    private String symbol(Level l) {
        switch (l) {
            case CLEAN: return "✓";
            case CAUTION: return "⚠";
            case WARNING: return "✕";
            default: return "ℹ";
        }
    }
}