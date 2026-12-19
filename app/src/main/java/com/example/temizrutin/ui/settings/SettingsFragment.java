package com.example.temizrutin.ui.settings;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.temizrutin.R;
import com.example.temizrutin.data.local.SensitiveIngredient;
import com.example.temizrutin.databinding.FragmentSettingsBinding;
import com.google.android.material.chip.Chip;

import java.util.List;

public class SettingsFragment extends Fragment {

    private static final String[] SUGGESTIONS = {
            "parfum", "alcohol denat", "paraben", "limonene", "linalool",
            "sodium lauryl sulfate"
    };

    private FragmentSettingsBinding binding;
    private SettingsViewModel viewModel;

    public SettingsFragment() {
        super(R.layout.fragment_settings);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentSettingsBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);

        // Önce mevcut değeri yaz, sonra dinleyiciyi bağla (gereksiz tetiklenmesin)
        binding.switchAlcohol.setChecked(viewModel.isAlcoholWarningOn());
        binding.switchAlcohol.setOnCheckedChangeListener(
                (button, checked) -> viewModel.setAlcoholWarningOn(checked));

        binding.switchFragrance.setChecked(viewModel.isFragranceFreeHighlightOn());
        binding.switchFragrance.setOnCheckedChangeListener(
                (button, checked) -> viewModel.setFragranceFreeHighlightOn(checked));

        binding.addButton.setOnClickListener(v -> addFromInput());
        binding.sensitiveInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addFromInput();
                return true;
            }
            return false;
        });

        for (String suggestion : SUGGESTIONS) {
            Chip chip = new Chip(requireContext());
            chip.setText(suggestion);
            chip.setOnClickListener(v -> viewModel.addSensitive(suggestion));
            binding.suggestionChips.addView(chip);
        }

        viewModel.getSensitive().observe(getViewLifecycleOwner(), this::showSensitive);
    }

    private void addFromInput() {
        String text = String.valueOf(binding.sensitiveInput.getText()).trim();
        if (text.isEmpty()) return;
        viewModel.addSensitive(text);
        binding.sensitiveInput.setText("");

        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(binding.sensitiveInput.getWindowToken(), 0);
    }

    private void showSensitive(List<SensitiveIngredient> list) {
        if (binding == null) return;
        binding.sensitiveChips.removeAllViews();
        binding.sensitiveEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        for (SensitiveIngredient s : list) {
            Chip chip = new Chip(requireContext());
            chip.setText(s.name);
            chip.setCloseIconVisible(true);
            chip.setOnCloseIconClickListener(v -> viewModel.deleteSensitive(s.id));
            binding.sensitiveChips.addView(chip);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}