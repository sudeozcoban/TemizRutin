package com.example.temizrutin.ui.search;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.temizrutin.R;
import com.example.temizrutin.databinding.FragmentSearchBinding;
import com.example.temizrutin.model.Product;
import com.example.temizrutin.model.Resource;
import com.example.temizrutin.ui.common.ProductAdapter;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import java.util.List;
import android.content.Intent;
import com.example.temizrutin.ui.detail.DetailActivity;

public class SearchFragment extends Fragment {

    private FragmentSearchBinding binding;
    private SearchViewModel viewModel;
    private ProductAdapter adapter;

    public SearchFragment() {
        super(R.layout.fragment_search);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentSearchBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        adapter = new ProductAdapter(this::onProductClicked);
        binding.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recycler.setAdapter(adapter);

        binding.searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearch(binding.searchInput.getText().toString());
                return true;
            }
            return false;
        });
        binding.searchLayout.setEndIconOnClickListener(v -> startBarcodeScan());
        binding.retryButton.setOnClickListener(v -> viewModel.retry());

        showMessage("Bir ürün adı yazın ya da barkodu taratın.", false);

        viewModel.getResults().observe(getViewLifecycleOwner(), this::render);
    }

    private void runSearch(String text) {
        String q = text == null ? "" : text.trim();
        hideKeyboard();
        if (q.isEmpty()) {
            adapter.submitList(null);
            showMessage("Bir ürün adı yazın ya da barkodu taratın.", false);
            return;
        }
        viewModel.search(q);
    }

    private void render(Resource<List<Product>> r) {
        if (binding == null) return;
        switch (r.status) {
            case LOADING:
                adapter.submitList(null);
                binding.stateContainer.setVisibility(View.GONE);
                binding.progress.setVisibility(View.VISIBLE);
                break;
            case SUCCESS:
                binding.progress.setVisibility(View.GONE);
                if (r.data == null || r.data.isEmpty()) {
                    adapter.submitList(null);
                    showMessage("Sonuç bulunamadı. Başka bir isim ya da barkodla deneyin.", false);
                } else {
                    binding.stateContainer.setVisibility(View.GONE);
                    adapter.submitList(r.data);
                    binding.recycler.scrollToPosition(0);
                }
                break;
            case ERROR:
                binding.progress.setVisibility(View.GONE);
                adapter.submitList(null);
                showMessage(r.message, true);
                break;
        }
    }

    private void showMessage(String text, boolean showRetry) {
        binding.progress.setVisibility(View.GONE);
        binding.stateText.setText(text);
        binding.retryButton.setVisibility(showRetry ? View.VISIBLE : View.GONE);
        binding.stateContainer.setVisibility(View.VISIBLE);
    }

    private void onProductClicked(Product product) {
        Intent intent = new Intent(requireContext(), DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_PRODUCT, product);
        startActivity(intent);
    }

    private void startBarcodeScan() {
        GmsBarcodeScannerOptions options = new GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                        Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E)
                .build();
        GmsBarcodeScanner scanner = GmsBarcodeScanning.getClient(requireContext(), options);
        scanner.startScan()
                .addOnSuccessListener(barcode -> {
                    if (binding == null) return;
                    String value = barcode.getRawValue();
                    if (value != null) {
                        binding.searchInput.setText(value);
                        runSearch(value);
                    }
                })
                .addOnFailureListener(e -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(),
                                "Barkod okuyucu açılamadı: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(binding.searchInput.getWindowToken(), 0);
        binding.searchInput.clearFocus();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}