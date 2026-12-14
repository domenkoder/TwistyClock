package com.domenkoder.twistyclock.ui;

import android.animation.ObjectAnimator;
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
import com.domenkoder.twistyclock.utils.StatsCalculator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.List;

/**
 * Fragment za časovnik (Timer) z prikazom osebnega rekorda (PB), animacijami ob rušenju rekordov,
 * ogledom (15s inspection) in upravljanjem s kaznimi (+2, DNF).
 */
public class TimerFragment extends Fragment {

    public interface SolveCallback {
        void onSolveAdded();
    }

    private SolveCallback solveCallback;
    private TextView tvScramble, tvTimer, tvHint, tvPbDisplay;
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
        btnNewScramble = view.findViewById(R.id.btnNewScramble);
        switchInspection = view.findViewById(R.id.switchInspection);
        rootLayout = view.findViewById(R.id.timerRootLayout);
        layoutPostSolve = view.findViewById(R.id.layoutPostSolve);
        btnLastPlus2 = view.findViewById(R.id.btnLastPlus2);
        btnLastDnf = view.findViewById(R.id.btnLastDnf);
        btnLastDelete = view.findViewById(R.id.btnLastDelete);

        loadSolvesAndPb();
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

    private void loadSolvesAndPb() {
        if (getContext() == null) return;
        solves = SolveRepository.loadSolves(requireContext());
        long pb = StatsCalculator.getBestTime(solves);
        if (pb > 0) {
            tvPbDisplay.setText("PB: " + Solve.formatMs(pb));
        } else {
            tvPbDisplay.setText("PB: --");
        }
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
                loadSolvesAndPb();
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
        tvTimer.setTextColor(0xFF6200EE);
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

        // Pridobi prejšnji PB in prejšnji najboljši Ao5 preden shranimo nov rešitev
        long previousPb = StatsCalculator.getBestTime(solves);
        long previousBestAo5 = StatsCalculator.getBestAverage(solves, 5);

        Solve.Penalty penalty = Solve.Penalty.NONE;
        saveSolveResult(elapsedTimeMs, penalty);

        // Preveri, ali je bil zrušen PB ali Ao5
        long newPb = StatsCalculator.getBestTime(solves);
        long newAo5 = StatsCalculator.calculateAverage(solves, 5);
        long newBestAo5 = StatsCalculator.getBestAverage(solves, 5);

        boolean brokePb = (previousPb <= 0 && newPb > 0) || (newPb > 0 && newPb < previousPb);
        boolean brokeAo5 = (previousBestAo5 <= 0 && newBestAo5 > 0) || (newBestAo5 > 0 && newBestAo5 < previousBestAo5);

        if (brokePb) {
            playCelebrationAnimation();
            Toast.makeText(requireContext(), "🎉 Čestitke! Nov osebni rekord (PB): " + Solve.formatMs(newPb), Toast.LENGTH_LONG).show();
        } else if (brokeAo5) {
            playCelebrationAnimation();
            Toast.makeText(requireContext(), "🏆 Čestitke! Novo najboljše povprečje Ao5: " + Solve.formatMs(newBestAo5), Toast.LENGTH_LONG).show();
        }

        tvHint.setText("Rešeno! Tapni za naslednji premešalec");
        layoutPostSolve.setVisibility(View.VISIBLE);
        loadSolvesAndPb();
    }

    /**
     * Predvaja animacijo (utripanje/povečava) obrušenju rekorda.
     */
    private void playCelebrationAnimation() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(tvTimer, "scaleX", 1f, 1.25f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(tvTimer, "scaleY", 1f, 1.25f, 1f);
        scaleX.setDuration(400);
        scaleY.setDuration(400);
        scaleX.start();
        scaleY.start();
    }

    private void saveSolveResult(long timeMs, Solve.Penalty penalty) {
        solves = SolveRepository.loadSolves(requireContext());
        Solve lastSolve = new Solve(System.currentTimeMillis(), timeMs, currentScramble, penalty, System.currentTimeMillis());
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
        loadSolvesAndPb();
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
        loadSolvesAndPb();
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
