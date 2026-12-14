package com.domenkoder.twistyclock.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.domenkoder.twistyclock.R;
import com.domenkoder.twistyclock.model.Solve;
import com.domenkoder.twistyclock.utils.SolveRepository;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Fragment za nastavitve aplikacije (izbira teme - temni/svetli način, brisanje zgodovine, informacije o aplikaciji).
 */
public class SettingsFragment extends Fragment {

    private static final String PREF_NAME = "twistyclock_prefs";
    private static final String KEY_THEME_MODE = "theme_mode";

    private RadioGroup radioGroupTheme;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        radioGroupTheme = view.findViewById(R.id.radioGroupTheme);
        MaterialButton btnClearAllData = view.findViewById(R.id.btnClearAllData);

        loadThemeSetting();

        radioGroupTheme.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioDark) {
                setAppTheme(AppCompatDelegate.MODE_NIGHT_YES);
            } else if (checkedId == R.id.radioLight) {
                setAppTheme(AppCompatDelegate.MODE_NIGHT_NO);
            } else if (checkedId == R.id.radioSystem) {
                setAppTheme(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            }
        });

        btnClearAllData.setOnClickListener(v -> showClearDataConfirmationDialog());

        return view;
    }

    private void loadThemeSetting() {
        if (getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int themeMode = prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_YES); // Privzeto temni način

        if (themeMode == AppCompatDelegate.MODE_NIGHT_YES) {
            radioGroupTheme.check(R.id.radioDark);
        } else if (themeMode == AppCompatDelegate.MODE_NIGHT_NO) {
            radioGroupTheme.check(R.id.radioLight);
        } else {
            radioGroupTheme.check(R.id.radioSystem);
        }
    }

    private void setAppTheme(int mode) {
        if (getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    private void showClearDataConfirmationDialog() {
        if (getContext() == null) return;
        new AlertDialog.Builder(requireContext())
                .setTitle("Počisti vso zgodovino")
                .setMessage("Ali ste prepričani, da želite izbrisati vse shranjene rešitve in statistiko? Tega dejanja ni mogoče razveljaviti.")
                .setPositiveButton("Izbriši", (dialog, which) -> {
                    List<Solve> emptyList = new ArrayList<>();
                    SolveRepository.saveSolves(requireContext(), emptyList);
                    Toast.makeText(requireContext(), "Vsi podatki so bili uspešno izbrisani", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Prekliči", null)
                .show();
    }
}
