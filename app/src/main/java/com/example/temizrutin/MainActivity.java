package com.example.temizrutin;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.temizrutin.databinding.ActivityMainBinding;
import com.example.temizrutin.ui.routine.RoutineFragment;
import com.example.temizrutin.ui.search.SearchFragment;
import com.example.temizrutin.ui.settings.SettingsFragment;

public class MainActivity extends AppCompatActivity {

    private static final String TAG_SEARCH = "search";
    private static final String TAG_ROUTINE = "routine";
    private static final String TAG_SETTINGS = "settings";

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // İlk açılışta üç fragment eklenir; ekran dönünce sistem onları kendisi geri getirir
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .setReorderingAllowed(true)
                    .add(R.id.fragment_container, new SearchFragment(), TAG_SEARCH)
                    .add(R.id.fragment_container, new RoutineFragment(), TAG_ROUTINE)
                    .add(R.id.fragment_container, new SettingsFragment(), TAG_SETTINGS)
                    .commitNow();
            showTab(TAG_SEARCH);
        }

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_search) {
                showTab(TAG_SEARCH);
            } else if (id == R.id.nav_routine) {
                showTab(TAG_ROUTINE);
            } else if (id == R.id.nav_settings) {
                showTab(TAG_SETTINGS);
            }
            return true;
        });
    }

    private void showTab(String tag) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction tx = fm.beginTransaction().setReorderingAllowed(true);
        for (String t : new String[]{TAG_SEARCH, TAG_ROUTINE, TAG_SETTINGS}) {
            Fragment f = fm.findFragmentByTag(t);
            if (f == null) continue;
            if (t.equals(tag)) tx.show(f); else tx.hide(f);
        }
        tx.commit();
    }
}