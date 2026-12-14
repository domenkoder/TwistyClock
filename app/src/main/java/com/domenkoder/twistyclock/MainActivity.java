package com.domenkoder.twistyclock;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.domenkoder.twistyclock.ui.HistoryFragment;
import com.domenkoder.twistyclock.ui.StatsFragment;
import com.domenkoder.twistyclock.ui.TimerFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Glavna aktivnost aplikacije Twisty Clock, ki upravlja s spodnjo navigacijo (BottomNavigationView)
 * in preklaplja med tremi glavnimi zasloni: Časovnik, Zgodovina in Statistika.
 */
public class MainActivity extends AppCompatActivity {

    private TimerFragment timerFragment;
    private HistoryFragment historyFragment;
    private StatsFragment statsFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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

        timerFragment.setSolveCallback(() -> {
            // Ob vsakem novem reševanju osvežimo tudi podatke v zgodovini in statistiki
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
