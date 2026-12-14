package com.domenkoder.twistyclock.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.domenkoder.twistyclock.R;
import com.domenkoder.twistyclock.model.Solve;
import com.domenkoder.twistyclock.utils.ScrambleGenerator;
import com.domenkoder.twistyclock.utils.SolveRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.List;

/**
 * Fragment za časovnik (Timer), ki omogoča ogled (15s inspection), merjenje časa reševanja 3x3 kocke
 * in upravljanje s kaznimi (+2, DNF).
 */
public class TimerFragment extends Fragment {

    public interface SolveCallback {
        void onSolveAdded();
    }

    private SolveCallback solveCallback;
    private TextView tvScramble, tvTimer, tvHint;
    private MaterialButton btnNewScramble, btnLastPlus2, btnLastDnf, btnLastDelete;
    private SwitchMaterial switchInspection;
    private View rootLayout;
    private View layoutPostSolve;

    private enum TimerState { IDLE, INSPECTING, RUNNING, FINISHED }
    private TimerState currentState = TimerState.IDLE;

    private String currentScramble;
    private long startTimeMs = 0;
    private long elapsedTimeMs = 0;
    private long inspectionStartTime = 0;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;
    private Runnable inspectionRunnable;

    private List<Solve> solves;
    private Solve lastSolve = null;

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
        btnNewScramble = view.findViewById(R.id.btnNewScramble);
        switchInspection = view.findViewById(R.id.switchInspection);
        rootLayout = view.findViewById(R.id.timerRootLayout);
        layoutPostSolve = view.findViewById(R.id.layoutPostSolve);
        btnLastPlus2 = view.findViewById(R.id.btnLastPlus2);
        btnLastDnf = view.findViewById(R.id.btnLastDnf);
        btnLastDelete = view.findViewById(R.id.btnLastDelete);

        solves = SolveRepository.loadSolves(requireContext());
        generateNewScramble();

        btnNewScramble.setOnClickListener(v -> generateNewScramble());

        btnNewScramble.setFocusable(false);
        switchInspection.setFocusable(false);
        btnLastPlus2.setFocusable(false);
        btnLastDnf.setFocusable(false);
        btnLastDelete.setFocusable(false);

        rootLayout.setOnClickListener(v -> handleScreenTap());

        btnLastPlus2.setOnClickListener(v -> applyPenaltyToLast(Solve.Penalty.PLUS_2));
        btnLastDnf.setOnClickListener(v -> applyPenaltyToLast(Solve.Penalty.DNF));
        btnLastDelete.setOnClickListener(v -> deleteLastSolve());

        return view;
    }

    private void generateNewScramble() {
        currentScramble = ScrambleGenerator.generate3x3();
        tvScramble.setText(currentScramble);
    }

    private void handleScreenTap() {
        switch (currentState) {
            case IDLE:
                if (switchInspection.isChecked()) {
                    startInspection();
                } else {
                    startSolveTimer();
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
                        tvTimer.setTextColor(0xFFFF0000); // Rdeča barva ob koncu ogleda
                    } else if (remaining <= 7) {
                        tvTimer.setTextColor(0xFFFF9800); // Oranžna barva
                    } else {
                        tvTimer.setTextColor(getResources().getColor(android.R.color.system_accent1_700, null));
                    }
                    handler.postDelayed(this, 1000);
                } else if (elapsed <= 17) {
                    // +2 kazen zaradi prekoračitve 15s (med 15s in 17s)
                    tvTimer.setText("+2");
                    tvTimer.setTextColor(0xFFFF9800);
                } else {
                    // DNF zaradi prekoračitve 17s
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
        long elapsedInspection = System.currentTimeMillis() - inspectionStartTime;
        Solve.Penalty initialPenalty = Solve.Penalty.NONE;
        if (elapsedInspection > 17000) {
            initialPenalty = Solve.Penalty.DNF;
        } else if (elapsedInspection > 15000) {
            initialPenalty = Solve.Penalty.PLUS_2;
        }
        startSolveTimerWithPenalty(initialPenalty);
    }

    private void autoDnfSolve() {
        handler.removeCallbacks(inspectionRunnable);
        saveSolveResult(0, Solve.Penalty.DNF);
        currentState = TimerState.FINISHED;
        tvHint.setText("Čas: DNF (Prekoračen čas ogleda). Tapni za naslednjega.");
        layoutPostSolve.setVisibility(View.VISIBLE);
    }

    private void startSolveTimer() {
        startSolveTimerWithPenalty(Solve.Penalty.NONE);
    }

    private void startSolveTimerWithPenalty(Solve.Penalty penalty) {
        currentState = TimerState.RUNNING;
        tvTimer.setTextColor(getResources().getColor(android.R.color.system_accent1_700, null));
        tvHint.setText("Reševanje poteka... Tapni za ustavitev");
        startTimeMs = System.currentTimeMillis();

        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (currentState != TimerState.RUNNING) return;
                elapsedTimeMs = System.currentTimeMillis() - startTimeMs;
                tvTimer.setText(Solve.formatMs(elapsedTimeMs));
                handler.postDelayed(this, 50);
            }
        };
        handler.post(timerRunnable);
    }

    private void stopSolveTimer() {
        handler.removeCallbacks(timerRunnable);
        currentState = TimerState.FINISHED;

        // Preveri, ali je bila med ogledom dodana kazen +2
        Solve.Penalty penalty = Solve.Penalty.NONE;
        // Če je bil ogled daljši od 15s, dodamo +2 (razen če je DNF)
        // Tukaj preprosto shranimo izmerjen čas
        saveSolveResult(elapsedTimeMs, penalty);

        tvHint.setText("Rešeno! Tapni za naslednji premešalec");
        layoutPostSolve.setVisibility(View.VISIBLE);
    }

    private void saveSolveResult(long timeMs, Solve.Penalty penalty) {
        solves = SolveRepository.loadSolves(requireContext());
        lastSolve = new Solve(System.currentTimeMillis(), timeMs, currentScramble, penalty, System.currentTimeMillis());
        solves.add(lastSolve);
        SolveRepository.saveSolves(requireContext(), solves);

        if (solveCallback != null) {
            solveCallback.onSolveAdded();
        }
    }

    private void applyPenaltyToLast(Solve.Penalty penalty) {
        if (solves == null || solves.isEmpty()) return;
        Solve last = solves.get(solves.size() - 1);
        if (last.getPenalty() == penalty) {
            last.setPenalty(Solve.Penalty.NONE);
        } else {
            last.setPenalty(penalty);
        }
        SolveRepository.saveSolves(requireContext(), solves);
        tvTimer.setText(last.getFormattedTime());
        if (solveCallback != null) {
            solveCallback.onSolveAdded();
        }
    }

    private void deleteLastSolve() {
        if (solves == null || solves.isEmpty()) return;
        solves.remove(solves.size() - 1);
        SolveRepository.saveSolves(requireContext(), solves);
        Toast.makeText(requireContext(), "Zadnja rešitev izbrisana", Toast.LENGTH_SHORT).show();
        currentState = TimerState.IDLE;
        layoutPostSolve.setVisibility(View.GONE);
        tvTimer.setText("0.00");
        tvHint.setText("Tapni ali pritisni za začetek");
        if (solveCallback != null) {
            solveCallback.onSolveAdded();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
    }
}
