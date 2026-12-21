package com.domenkoder.twistyclock.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.domenkoder.twistyclock.R;
import com.domenkoder.twistyclock.model.Solve;
import com.domenkoder.twistyclock.utils.SolveRepository;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Fragment za prikaz zgodovine rešitev za trenutno aktivno sejo po navdihu Twisty Timerja.
 * Omogoča urejanje kazni in brisanje z varnostnimi preverbami.
 */
public class HistoryFragment extends Fragment implements HistoryAdapter.OnSolveActionListener {

    private RecyclerView recyclerView;
    private TextView tvEmptyHistory;
    private HistoryAdapter adapter;
    private List<Solve> sessionSolves = new ArrayList<>();
    private List<Solve> allSolves = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewSolves);
        tvEmptyHistory = view.findViewById(R.id.tvEmptyHistory);
        MaterialButton btnClearHistory = view.findViewById(R.id.btnClearHistory);

        loadData();

        btnClearHistory.setOnClickListener(v -> clearSessionHistory());

        return view;
    }

    public void loadData() {
        if (getContext() == null) return;
        allSolves = SolveRepository.loadSolves(requireContext());
        String activeSessionId = SolveRepository.getActiveSessionId(requireContext());

        sessionSolves = new ArrayList<>();
        for (Solve s : allSolves) {
            if (s.getSessionId().equals(activeSessionId)) {
                sessionSolves.add(s);
            }
        }

        List<Solve> displayList = new ArrayList<>(sessionSolves);
        Collections.reverse(displayList);

        if (adapter == null) {
            adapter = new HistoryAdapter(displayList, this);
            if (recyclerView != null) {
                recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
                recyclerView.setAdapter(adapter);
            }
        } else {
            adapter.setSolves(displayList);
        }

        if (tvEmptyHistory != null && recyclerView != null) {
            if (displayList.isEmpty()) {
                tvEmptyHistory.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                tvEmptyHistory.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    @Override
    public void onPenaltyPlus2(int position) {
        if (getContext() == null) return;
        updateTargetSolvePenalty(position, Solve.Penalty.PLUS_2);
    }

    @Override
    public void onPenaltyDnf(int position) {
        if (getContext() == null) return;
        updateTargetSolvePenalty(position, Solve.Penalty.DNF);
    }

    private void updateTargetSolvePenalty(int position, Solve.Penalty penalty) {
        allSolves = SolveRepository.loadSolves(requireContext());
        String activeSessionId = SolveRepository.getActiveSessionId(requireContext());

        List<Solve> currentSession = new ArrayList<>();
        for (Solve s : allSolves) {
            if (s.getSessionId().equals(activeSessionId)) {
                currentSession.add(s);
            }
        }
        Collections.reverse(currentSession); // ker je prikaz obrnjen

        if (position < 0 || position >= currentSession.size()) return;
        Solve target = currentSession.get(position);

        for (Solve s : allSolves) {
            if (s.getId() == target.getId()) {
                if (s.getPenalty() == penalty) {
                    s.setPenalty(Solve.Penalty.NONE);
                } else {
                    s.setPenalty(penalty);
                }
                break;
            }
        }

        SolveRepository.saveSolves(requireContext(), allSolves);
        loadData();
    }

    @Override
    public void onDelete(int position) {
        if (getContext() == null) return;
        allSolves = SolveRepository.loadSolves(requireContext());
        String activeSessionId = SolveRepository.getActiveSessionId(requireContext());

        List<Solve> currentSession = new ArrayList<>();
        for (Solve s : allSolves) {
            if (s.getSessionId().equals(activeSessionId)) {
                currentSession.add(s);
            }
        }
        Collections.reverse(currentSession);

        if (position < 0 || position >= currentSession.size()) return;
        Solve target = currentSession.get(position);

        allSolves.removeIf(s -> s.getId() == target.getId());
        SolveRepository.saveSolves(requireContext(), allSolves);
        loadData();
        Toast.makeText(requireContext(), "Rešitev izbrisana", Toast.LENGTH_SHORT).show();
    }

    private void clearSessionHistory() {
        if (getContext() == null) return;
        allSolves = SolveRepository.loadSolves(requireContext());
        String activeSessionId = SolveRepository.getActiveSessionId(requireContext());

        allSolves.removeIf(s -> s.getSessionId().equals(activeSessionId));
        SolveRepository.saveSolves(requireContext(), allSolves);
        loadData();
        Toast.makeText(requireContext(), "Seja je bila očiščena", Toast.LENGTH_SHORT).show();
    }
}
