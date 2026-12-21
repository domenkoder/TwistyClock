package com.domenkoder.twistyclock.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.domenkoder.twistyclock.R;
import com.domenkoder.twistyclock.model.Solve;
import com.domenkoder.twistyclock.utils.SolveRepository;
import com.domenkoder.twistyclock.utils.StatsCalculator;

import java.util.List;

/**
 * Fragment za prikaz naprednih statistik za trenutno aktivno sejo (PB, mean, ao5, ao12, ao50, ao10, standardni odklon, graf).
 */
public class StatsFragment extends Fragment {

    private TextView tvStatBest, tvStatMean, tvStatAo5, tvStatAo12, tvStatAo10Ao50, tvStatTotal, tvStatStdDev;
    private LineGraphView lineGraphView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);

        tvStatBest = view.findViewById(R.id.tvStatBest);
        tvStatMean = view.findViewById(R.id.tvStatMean);
        tvStatAo5 = view.findViewById(R.id.tvStatAo5);
        tvStatAo12 = view.findViewById(R.id.tvStatAo12);
        tvStatAo10Ao50 = view.findViewById(R.id.tvStatAo10Ao50);
        tvStatTotal = view.findViewById(R.id.tvStatTotal);
        tvStatStdDev = view.findViewById(R.id.tvStatStdDev);
        lineGraphView = view.findViewById(R.id.lineGraphView);

        updateStats();

        return view;
    }

    public void updateStats() {
        if (getContext() == null) return;
        String activeSessionId = SolveRepository.getActiveSessionId(requireContext());
        List<Solve> solves = SolveRepository.loadSolvesForSession(requireContext(), activeSessionId);

        tvStatTotal.setText(String.valueOf(solves.size()));

        long best = StatsCalculator.getBestTime(solves);
        tvStatBest.setText(best > 0 ? Solve.formatMs(best) : "--");

        long mean = StatsCalculator.calculateMean(solves);
        tvStatMean.setText(mean > 0 ? Solve.formatMs(mean) : "--");

        double stdDev = StatsCalculator.calculateStandardDeviation(solves);
        tvStatStdDev.setText(stdDev >= 0 ? Solve.formatMs((long) stdDev) : "--");

        // Ao5
        long ao5 = StatsCalculator.calculateAverage(solves, 5);
        long bestAo5 = StatsCalculator.getBestAverage(solves, 5);
        tvStatAo5.setText((ao5 > 0 ? Solve.formatMs(ao5) : "--") + " / " + (bestAo5 > 0 ? Solve.formatMs(bestAo5) : "--"));

        // Ao12
        long ao12 = StatsCalculator.calculateAverage(solves, 12);
        long bestAo12 = StatsCalculator.getBestAverage(solves, 12);
        tvStatAo12.setText((ao12 > 0 ? Solve.formatMs(ao12) : "--") + " / " + (bestAo12 > 0 ? Solve.formatMs(bestAo12) : "--"));

        // Ao10 and Ao50
        long ao10 = StatsCalculator.calculateAverage(solves, 10);
        long ao50 = StatsCalculator.calculateAverage(solves, 50);
        tvStatAo10Ao50.setText((ao10 > 0 ? Solve.formatMs(ao10) : "--") + " / " + (ao50 > 0 ? Solve.formatMs(ao50) : "--"));

        // Posodobi graf
        lineGraphView.setSolves(solves);
    }

    @Override
    public void onResume() {
        super.onResume();
        updateStats();
    }
}
