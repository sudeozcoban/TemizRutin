package com.example.temizrutin.ui.routine;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.temizrutin.R;
import com.example.temizrutin.databinding.FragmentRoutineBinding;
import com.example.temizrutin.model.AnalysisResult.Level;
import com.example.temizrutin.model.Conflict;
import com.example.temizrutin.model.Product;
import com.example.temizrutin.ui.common.ProductAdapter;
import com.example.temizrutin.ui.detail.DetailActivity;
import com.example.temizrutin.util.LevelStyle;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class RoutineFragment extends Fragment {

    private static final int MAX_SHOWN_CONFLICTS = 3;

    private FragmentRoutineBinding binding;
    private RoutineViewModel viewModel;
    private ProductAdapter adapter;

    public RoutineFragment() {
        super(R.layout.fragment_routine);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentRoutineBinding.bind(view);
        viewModel = new ViewModelProvider(this).get(RoutineViewModel.class);

        adapter = new ProductAdapter(this::openDetail);
        binding.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recycler.setAdapter(adapter);
        attachSwipeToDelete();

        viewModel.getProducts().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            binding.emptyText.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
        viewModel.getConflicts().observe(getViewLifecycleOwner(), this::showConflicts);
    }

    private void openDetail(Product product) {
        Intent intent = new Intent(requireContext(), DetailActivity.class);
        intent.putExtra(DetailActivity.EXTRA_PRODUCT, product);
        startActivity(intent);
    }

    private void attachSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                int position = vh.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION) return;
                Product removed = adapter.getCurrentList().get(position);
                viewModel.remove(removed);
                Snackbar.make(binding.getRoot(), "Rutinden çıkarıldı", Snackbar.LENGTH_LONG)
                        .setAction("Geri al", v -> viewModel.restore(removed))
                        .show();
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(binding.recycler);
    }

    private void showConflicts(List<Conflict> list) {
        if (binding == null) return;
        if (list == null || list.isEmpty()) {
            binding.conflictCard.setVisibility(View.GONE);
            return;
        }

        Level top = list.get(0).level; // liste ciddiyete göre sıralı geliyor
        int fg = ContextCompat.getColor(requireContext(), LevelStyle.fg(top));
        binding.conflictCard.setCardBackgroundColor(
                ContextCompat.getColor(requireContext(), LevelStyle.bg(top)));
        binding.conflictTitle.setTextColor(fg);
        binding.conflictTitle.setText("Rutininde " + list.size() + " olası çakışma var");

        binding.conflictContainer.removeAllViews();
        int shown = Math.min(MAX_SHOWN_CONFLICTS, list.size());
        for (int i = 0; i < shown; i++) {
            Conflict c = list.get(i);
            addLine(c.first.name + " + " + c.second.name + "\n"
                    + c.message + " (" + c.ingredientFirst + " + " + c.ingredientSecond + ")", fg);
        }
        if (list.size() > shown) {
            addLine("+" + (list.size() - shown) + " çakışma daha", fg);
        }
        binding.conflictCard.setVisibility(View.VISIBLE);
    }

    private void addLine(String text, int color) {
        TextView tv = new TextView(requireContext());
        tv.setText("⚠ " + text);
        tv.setTextColor(color);
        tv.setTextSize(14);
        tv.setPadding(0, 6, 0, 6);
        binding.conflictContainer.addView(tv);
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