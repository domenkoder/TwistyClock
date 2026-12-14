package com.domenkoder.twistyclock;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.domenkoder.twistyclock.ui.HistoryFragment;
import com.domenkoder.twistyclock.ui.SettingsFragment;
import com.domenkoder.twistyclock.ui.StatsFragment;
import com.domenkoder.twistyclock.ui.TimerFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Glavna aktivnost aplikacije Twisty Clock, ki upravlja s spodnjo navigacijo (BottomNavigationView),
 * temnim načinom in preklaplja med štirimi glavnimi zasloni: Časovnik, Zgodovina, Statistika in Nastavitve.
 */
public class MainActivity extends AppCompatActivity {

    private static final String PREF_NAME = "twistyclock_prefs";
    private static final String KEY_THEME_MODE = "theme_mode";

    private TimerFragment timerFragment;
    private HistoryFragment historyFragment;
    private StatsFragment statsFragment;
    private SettingsFragment settingsFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Naloži in nastavi shranjen način teme (privzeto temni način - MODE_NIGHT_YES)
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int themeMode = prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_YES);
        AppCompatDelegate.setDefaultNightMode(themeMode);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        timerFragment = new TimerFragment();
        historyFragment = new HistoryFragment();
        statsFragment = new StatsFragment();
        settingsFragment = new SettingsFragment();

        timerFragment.setSolveCallback(() -> {
            // Ob vsakem novem reševanju osvežimo zgodovino in statistiko
            historyFragment.loadData();
            statsFragment.updateStats();
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = timerFragment;
            int itemId = item.getItemId();
            if (itemId == R.id.nav_timer) {
                selectedFragment = timerFragment;
            } else if (itemId == R.id.nav_history) {
                historyFragment.loadData();
                selectedFragment = historyFragment;
            } else if (itemId == R.id.nav_stats) {
                statsFragment.updateStats();
                selectedFragment = statsFragment;
            } else if (itemId == R.id.nav_settings) {
                selectedFragment = settingsFragment;
            }

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, selectedFragment)
                    .commit();
            return true;
        });

        // Privzeto prikaži časovnik
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, timerFragment)
                    .commit();
        }
    }
}
