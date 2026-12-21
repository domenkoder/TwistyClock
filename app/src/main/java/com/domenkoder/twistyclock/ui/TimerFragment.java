package com.domenkoder.twistyclock.ui;

import android.animation.ObjectAnimator;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.domenkoder.twistyclock.R;
import com.domenkoder.twistyclock.model.Session;
import com.domenkoder.twistyclock.model.Solve;
import com.domenkoder.twistyclock.utils.ScrambleGenerator;
import com.domenkoder.twistyclock.utils.SolveRepository;
import com.domenkoder.twistyclock.utils.StatsCalculator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * Fragment za časovnik (Timer) z vizualnim prikazom premešane kocke (CubeVisualizerView),
 * hitrim izbirnikom sej (Chip), kopiranjem premešalca, ročnim vnosom, zen načinom, 3 decimalkami,
 * PB in animacijami ob rekordih.
 */
public class TimerFragment extends Fragment {

    private static final String PREF_NAME = "twistyclock_prefs";
    private static final String KEY_ZEN_MODE = "zen_mode";
    private static final String KEY_THREE_DECIMALS = "three_decimals";

    public interface SolveCallback {
        void onSolveAdded();
    }

    private SolveCallback solveCallback;
    private TextView tvScramble, tvTimer, tvHint, tvPbDisplay;
    private Chip chipActiveSession;
    private MaterialButton btnLastPlus2, btnLastDnf, btnLastDelete;
    private SwitchMaterial switchInspection;
    private View rootLayout;
    private View layoutPostSolve;
    private CubeVisualizerView cubeVisualizerView;

    private enum TimerState { IDLE, INSPECTING, RUNNING, FINISHED }
    private TimerState currentState = TimerState.IDLE;

    private String currentScramble;
    private long startTimeMs = 0;
    private long elapsedTimeMs = 0;
    private long inspectionStartTime = 0;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;
    private Runnable inspectionRunnable;

    private List<Solve> sessionSolves;
    private boolean zenMode = false;
    private boolean threeDecimals = false;

    public void setSolveCallback(SolveCallback callback) {
        this.solveCallback = callback;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_timer, container, false);

        tvScramble = view.findViewById(R.id.tvScramble);
        tvTimer = view.findViewById(R.id.tvTimer);
        tvHint = view.findViewById(R.id.tvHint);
        tvPbDisplay = view.findViewById(R.id.tvPbDisplay);
        chipActiveSession = view.findViewById(R.id.chipActiveSession);
        MaterialButton btnNewScramble = view.findViewById(R.id.btnNewScramble);
        MaterialButton btnManualEntry = view.findViewById(R.id.btnManualEntry);
        switchInspection = view.findViewById(R.id.switchInspection);
        rootLayout = view.findViewById(R.id.timerRootLayout);
        layoutPostSolve = view.findViewById(R.id.layoutPostSolve);
        btnLastPlus2 = view.findViewById(R.id.btnLastPlus2);
        btnLastDnf = view.findViewById(R.id.btnLastDnf);
        btnLastDelete = view.findViewById(R.id.btnLastDelete);
        cubeVisualizerView = view.findViewById(R.id.cubeVisualizerView);

        loadPreferencesAndData();
        generateNewScramble();

        btnNewScramble.setOnClickListener(v -> generateNewScramble());
        btnManualEntry.setOnClickListener(v -> showManualEntryDialog());
        chipActiveSession.setOnClickListener(v -> showManageSessionsDialog());

        // Kopiranje premešalca v odložišče ob kliku nanj
        tvScramble.setOnClickListener(v -> {
            if (getContext() != null && currentScramble != null) {
                ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("Rubiks Scramble", currentScramble);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(requireContext(), "Premešalec kopiran v odložišče!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnNewScramble.setFocusable(false);
        btnManualEntry.setFocusable(false);
        switchInspection.setFocusable(false);
        btnLastPlus2.setFocusable(false);
        btnLastDnf.setFocusable(false);
        btnLastDelete.setFocusable(false);

        rootLayout.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
            handleScreenTap();
        });

        btnLastPlus2.setOnClickListener(v -> applyPenaltyToLast(Solve.Penalty.PLUS_2));
        btnLastDnf.setOnClickListener(v -> applyPenaltyToLast(Solve.Penalty.DNF));
        btnLastDelete.setOnClickListener(v -> deleteLastSolve());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPreferencesAndData();
    }

    private void loadPreferencesAndData() {
        if (getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        zenMode = prefs.getBoolean(KEY_ZEN_MODE, false);
        threeDecimals = prefs.getBoolean(KEY_THREE_DECIMALS, false);

        String activeSessionId = SolveRepository.getActiveSessionId(requireContext());
        List<Session> sessions = SolveRepository.loadSessions(requireContext());
        String activeSessionName = sessions.stream()
                .filter(s -> s.getId().equals(activeSessionId))
                .map(Session::getName)
                .findFirst()
                .orElse("Session 1");

        chipActiveSession.setText(getString(R.string.active_session_format, activeSessionName));

        sessionSolves = SolveRepository.loadSolvesForSession(requireContext(), activeSessionId);
        long pb = StatsCalculator.getBestTime(sessionSolves);
        if (pb > 0) {
            tvPbDisplay.setText(getString(R.string.pb_format, Solve.formatMs(pb, threeDecimals)));
        } else {
            tvPbDisplay.setText(getString(R.string.pb_format, "--"));
        }
    }

    private void generateNewScramble() {
        currentScramble = ScrambleGenerator.generate3x3();
        tvScramble.setText(currentScramble);
        if (cubeVisualizerView != null) {
            cubeVisualizerView.setScramble(currentScramble);
        }
    }

    private void showManageSessionsDialog() {
        if (getContext() == null) return;
        List<Session> sessions = SolveRepository.loadSessions(requireContext());
        String activeId = SolveRepository.getActiveSessionId(requireContext());

        String[] sessionNames = sessions.stream()
                .map(Session::getName)
                .toArray(String[]::new);

        int checkedItem = IntStream.range(0, sessions.size())
                .filter(i -> sessions.get(i).getId().equals(activeId))
                .findFirst()
                .orElse(0);

        new AlertDialog.Builder(requireContext())
                .setTitle("Izberi ali upravljaj sejo")
                .setSingleChoiceItems(sessionNames, checkedItem, (dialog, which) -> {
                    Session selected = sessions.get(which);
                    SolveRepository.setActiveSessionId(requireContext(), selected.getId());
                    loadPreferencesAndData();
                    Toast.makeText(requireContext(), "Aktivna seja: " + selected.getName(), Toast.LENGTH_SHORT).show();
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
                        loadPreferencesAndData();
                        Toast.makeText(requireContext(), "Seja ustvarjena in aktivirana!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Prekliči", null)
                .show();
    }

    private void handleScreenTap() {
        switch (currentState) {
            case IDLE:
                if (switchInspection.isChecked()) {
                    startInspection();
                } else {
                    startSolveTimerWithPenalty();
                }
                break;
            case INSPECTING:
                stopInspectionAndStartSolve();
                break;
            case RUNNING:
                stopSolveTimer();
                break;
            case FINISHED:
                currentState = TimerState.IDLE;
                layoutPostSolve.setVisibility(View.GONE);
                generateNewScramble();
                tvTimer.setText("0.00");
                tvHint.setText("Tapni ali pritisni za začetek");
                loadPreferencesAndData();
                break;
        }
    }

    private void startInspection() {
        currentState = TimerState.INSPECTING;
        inspectionStartTime = System.currentTimeMillis();
        tvHint.setText("Ogled (15s)... Tapni za začetek reševanja");

        inspectionRunnable = new Runnable() {
            @Override
            public void run() {
                if (currentState != TimerState.INSPECTING) return;
                long elapsed = (System.currentTimeMillis() - inspectionStartTime) / 1000;
                long remaining = 15 - elapsed;

                if (remaining > 0) {
                    tvTimer.setText(String.valueOf(remaining));
                    if (remaining <= 3) {
                        tvTimer.setTextColor(0xFFFF0000);
                    } else if (remaining <= 7) {
                        tvTimer.setTextColor(0xFFFF9800);
                    } else {
                        tvTimer.setTextColor(0xFF6200EE);
                    }
                    handler.postDelayed(this, 1000);
                } else if (elapsed <= 17) {
                    tvTimer.setText("+2");
                    tvTimer.setTextColor(0xFFFF9800);
                } else {
                    tvTimer.setText("DNF");
                    tvTimer.setTextColor(0xFFFF0000);
                    autoDnfSolve();
                }
            }
        };
        handler.post(inspectionRunnable);
    }

    private void stopInspectionAndStartSolve() {
        handler.removeCallbacks(inspectionRunnable);
        startSolveTimerWithPenalty();
    }

    private void autoDnfSolve() {
        handler.removeCallbacks(inspectionRunnable);
        saveSolveResult(0, Solve.Penalty.DNF);
        currentState = TimerState.FINISHED;
        tvHint.setText("Čas: DNF (Prekoračen čas ogleda). Tapni za naslednjega.");
        layoutPostSolve.setVisibility(View.VISIBLE);
    }

    private void startSolveTimerWithPenalty() {
        currentState = TimerState.RUNNING;
        tvTimer.setTextColor(0xFF6200EE);
        tvHint.setText("Reševanje poteka... Tapni za ustavitev");
        startTimeMs = System.currentTimeMillis();

        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (currentState != TimerState.RUNNING) return;
                elapsedTimeMs = System.currentTimeMillis() - startTimeMs;
                if (zenMode) {
                    tvTimer.setText("Reševanje...");
                } else {
                    tvTimer.setText(Solve.formatMs(elapsedTimeMs, threeDecimals));
                }
                handler.postDelayed(this, 50);
            }
        };
        handler.post(timerRunnable);
    }

    private void stopSolveTimer() {
        handler.removeCallbacks(timerRunnable);
        currentState = TimerState.FINISHED;

        long previousPb = StatsCalculator.getBestTime(sessionSolves);
        long previousBestAo5 = StatsCalculator.getBestAverage(sessionSolves, 5);

        Solve.Penalty penalty = Solve.Penalty.NONE;
        saveSolveResult(elapsedTimeMs, penalty);

        long newPb = StatsCalculator.getBestTime(sessionSolves);
        long newBestAo5 = StatsCalculator.getBestAverage(sessionSolves, 5);

        boolean brokePb = (previousPb <= 0 && newPb > 0) || (newPb > 0 && newPb < previousPb);
        boolean brokeAo5 = (previousBestAo5 <= 0 && newBestAo5 > 0) || (newBestAo5 > 0 && newBestAo5 < previousBestAo5);

        if (brokePb) {
            playCelebrationAnimation();
            Toast.makeText(requireContext(), "🎉 Čestitke! Nov osebni rekord (PB): " + Solve.formatMs(newPb, threeDecimals), Toast.LENGTH_LONG).show();
        } else if (brokeAo5) {
            playCelebrationAnimation();
            Toast.makeText(requireContext(), "🏆 Čestitke! Novo najboljše povprečje Ao5: " + Solve.formatMs(newBestAo5, threeDecimals), Toast.LENGTH_LONG).show();
        }

        tvHint.setText("Rešeno! Tapni za naslednji premešalec");
        layoutPostSolve.setVisibility(View.VISIBLE);
        loadPreferencesAndData();
    }

    private void playCelebrationAnimation() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(tvTimer, "scaleX", 1f, 1.25f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(tvTimer, "scaleY", 1f, 1.25f, 1f);
        scaleX.setDuration(400);
        scaleY.setDuration(400);
        scaleX.start();
        scaleY.start();
    }

    private void saveSolveResult(long timeMs, Solve.Penalty penalty) {
        if (getContext() == null) return;
        List<Solve> allSolves = SolveRepository.loadSolves(requireContext());
        String activeSessionId = SolveRepository.getActiveSessionId(requireContext());
        Solve lastSolve = new Solve(System.currentTimeMillis(), timeMs, currentScramble, penalty, System.currentTimeMillis(), activeSessionId);
        allSolves.add(lastSolve);
        SolveRepository.saveSolves(requireContext(), allSolves);

        if (solveCallback != null) {
            solveCallback.onSolveAdded();
        }
    }

    private void showManualEntryDialog() {
        if (getContext() == null) return;
        EditText input = new EditText(requireContext());
        input.setHint("Vnesi čas v sekundah (npr. 12.34)");

        new AlertDialog.Builder(requireContext())
                .setTitle("Ročni vnos časa")
                .setView(input)
                .setPositiveButton("Dodaj", (dialog, which) -> {
                    String val = input.getText().toString().trim();
                    try {
                        double seconds = Double.parseDouble(val);
                        long ms = (long) (seconds * 1000);
                        saveSolveResult(ms, Solve.Penalty.NONE);
                        loadPreferencesAndData();
                        Toast.makeText(requireContext(), "Rešitev ročno dodana!", Toast.LENGTH_SHORT).show();
                        if (solveCallback != null) {
                            solveCallback.onSolveAdded();
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "Neveljaven format časa.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Prekliči", null)
                .show();
    }

    private void applyPenaltyToLast(Solve.Penalty penalty) {
        if (getContext() == null) return;
        List<Solve> allSolves = SolveRepository.loadSolves(requireContext());
        String activeSessionId = SolveRepository.getActiveSessionId(requireContext());
        
        Solve target = allSolves.stream()
                .filter(s -> s.getSessionId().equals(activeSessionId))
                .reduce((first, second) -> second)
                .orElse(null);

        if (target != null) {
            if (target.getPenalty() == penalty) {
                target.setPenalty(Solve.Penalty.NONE);
            } else {
                target.setPenalty(penalty);
            }
            SolveRepository.saveSolves(requireContext(), allSolves);
            tvTimer.setText(target.getFormattedTime(threeDecimals));
            loadPreferencesAndData();
            if (solveCallback != null) {
                solveCallback.onSolveAdded();
            }
        }
    }

    private void deleteLastSolve() {
        if (getContext() == null) return;
        List<Solve> allSolves = SolveRepository.loadSolves(requireContext());
        String activeSessionId = SolveRepository.getActiveSessionId(requireContext());

        Solve target = allSolves.stream()
                .filter(s -> s.getSessionId().equals(activeSessionId))
                .reduce((first, second) -> second)
                .orElse(null);

        if (target != null) {
            allSolves.remove(target);
            SolveRepository.saveSolves(requireContext(), allSolves);
            Toast.makeText(requireContext(), "Zadnja rešitev izbrisana", Toast.LENGTH_SHORT).show();
            currentState = TimerState.IDLE;
            layoutPostSolve.setVisibility(View.GONE);
            tvTimer.setText("0.00");
            tvHint.setText("Tapni ali pritisni za začetek");
            loadPreferencesAndData();
            if (solveCallback != null) {
                solveCallback.onSolveAdded();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
    }
}
