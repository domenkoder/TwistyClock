package com.domenkoder.twistyclock.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.domenkoder.twistyclock.R;
import com.domenkoder.twistyclock.model.Session;
import com.domenkoder.twistyclock.model.Solve;
import com.domenkoder.twistyclock.utils.SolveRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Fragment za napredne nastavitve aplikacije (videz/tema, seje kot v Twisty Timerju,
 * zen način, natančnost milisekund, uvoz/izvoz in brisanje podatkov).
 */
public class SettingsFragment extends Fragment {

    private static final String PREF_NAME = "twistyclock_prefs";
    private static final String KEY_THEME_MODE = "theme_mode";
    private static final String KEY_ZEN_MODE = "zen_mode";
    private static final String KEY_THREE_DECIMALS = "three_decimals";

    private RadioGroup radioGroupTheme;
    private SwitchMaterial switchZenMode, switchThreeDecimals;
    private MaterialButton btnManageSessions, btnExportData, btnImportData, btnClearAllData;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        radioGroupTheme = view.findViewById(R.id.radioGroupTheme);
        switchZenMode = view.findViewById(R.id.switchZenMode);
        switchThreeDecimals = view.findViewById(R.id.switchThreeDecimals);
        btnManageSessions = view.findViewById(R.id.btnManageSessions);
        btnExportData = view.findViewById(R.id.btnExportData);
        btnImportData = view.findViewById(R.id.btnImportData);
        btnClearAllData = view.findViewById(R.id.btnClearAllData);

        loadSettings();

        radioGroupTheme.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioDark) {
                setAppTheme(AppCompatDelegate.MODE_NIGHT_YES);
            } else if (checkedId == R.id.radioLight) {
                setAppTheme(AppCompatDelegate.MODE_NIGHT_NO);
            } else if (checkedId == R.id.radioSystem) {
                setAppTheme(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            }
        });

        switchZenMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putBoolean(KEY_ZEN_MODE, isChecked).apply();
        });

        switchThreeDecimals.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putBoolean(KEY_THREE_DECIMALS, isChecked).apply();
        });

        btnManageSessions.setOnClickListener(v -> showManageSessionsDialog());
        btnExportData.setOnClickListener(v -> showExportDialog());
        btnImportData.setOnClickListener(v -> showImportDialog());
        btnClearAllData.setOnClickListener(v -> showClearDataConfirmationDialog());

        return view;
    }

    private void loadSettings() {
        if (getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        
        int themeMode = prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_YES);
        if (themeMode == AppCompatDelegate.MODE_NIGHT_YES) {
            radioGroupTheme.check(R.id.radioDark);
        } else if (themeMode == AppCompatDelegate.MODE_NIGHT_NO) {
            radioGroupTheme.check(R.id.radioLight);
        } else {
            radioGroupTheme.check(R.id.radioSystem);
        }

        switchZenMode.setChecked(prefs.getBoolean(KEY_ZEN_MODE, false));
        switchThreeDecimals.setChecked(prefs.getBoolean(KEY_THREE_DECIMALS, false));
    }

    private void setAppTheme(int mode) {
        if (getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    private void showManageSessionsDialog() {
        if (getContext() == null) return;
        List<Session> sessions = SolveRepository.loadSessions(requireContext());
        String activeId = SolveRepository.getActiveSessionId(requireContext());

        String[] sessionNames = new String[sessions.size()];
        int checkedItem = 0;
        for (int i = 0; i < sessions.size(); i++) {
            sessionNames[i] = sessions.get(i).getName();
            if (sessions.get(i).getId().equals(activeId)) {
                checkedItem = i;
            }
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Upravljanje sej (Sessions)")
                .setSingleChoiceItems(sessionNames, checkedItem, (dialog, which) -> {
                    Session selected = sessions.get(which);
                    SolveRepository.setActiveSessionId(requireContext(), selected.getId());
                    Toast.makeText(requireContext(), "Izbrana seja: " + selected.getName(), Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .setPositiveButton("Nova seja", (dialog, which) -> showNewSessionDialog())
                .setNegativeButton("Zapri", null)
                .show();
    }

    private void showNewSessionDialog() {
        if (getContext() == null) return;
        EditText input = new EditText(requireContext());
        input.setHint("Ime seje (npr. One-Handed)");

        new AlertDialog.Builder(requireContext())
                .setTitle("Ustvari novo sejo")
                .setView(input)
                .setPositiveButton("Ustvari", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        List<Session> sessions = SolveRepository.loadSessions(requireContext());
                        String newId = "session_" + UUID.randomUUID().toString();
                        sessions.add(new Session(newId, name));
                        SolveRepository.saveSessions(requireContext(), sessions);
                        SolveRepository.setActiveSessionId(requireContext(), newId);
                        Toast.makeText(requireContext(), "Seja ustvarjena in aktivirana!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Prekliči", null)
                .show();
    }

    private void showExportDialog() {
        if (getContext() == null) return;
        String json = SolveRepository.exportDataToJson(requireContext());
        EditText editText = new EditText(requireContext());
        editText.setText(json);
        editText.setSelectAllOnFocus(true);

        new AlertDialog.Builder(requireContext())
                .setTitle("Izvoz podatkov (Backup JSON)")
                .setView(editText)
                .setPositiveButton("Kopiraj v odložišče", (dialog, which) -> {
                    ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData clip = ClipData.newPlainText("TwistyClock Backup", json);
                    if (clipboard != null) {
                        clipboard.setPrimaryClip(clip);
                        Toast.makeText(requireContext(), "Kopirano v odložišče!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Zapri", null)
                .show();
    }

    private void showImportDialog() {
        if (getContext() == null) return;
        EditText editText = new EditText(requireContext());
        editText.setHint("Prilepi JSON podatke tukaj...");

        new AlertDialog.Builder(requireContext())
                .setTitle("Uvoz podatkov (Restore JSON)")
                .setView(editText)
                .setPositiveButton("Uvozi", (dialog, which) -> {
                    String json = editText.getText().toString();
                    boolean success = SolveRepository.importDataFromJson(requireContext(), json);
                    if (success) {
                        Toast.makeText(requireContext(), "Podatki uspešno uvoženi!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(), "Napaka pri uvozu JSON podatkov.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Prekliči", null)
                .show();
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
