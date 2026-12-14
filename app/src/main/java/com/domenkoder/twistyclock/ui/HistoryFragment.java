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
 * Fragment za prikaz zgodovine vseh rešitev z možnostjo urejanja kazni (+2, DNF) in brisanja.
 * Vsebuje varnostne preverbe za preprečevanje zrušitev (crashov).
 */
public class HistoryFragment extends Fragment implements HistoryAdapter.OnSolveActionListener {

    private RecyclerView recyclerView;
    private TextView tvEmptyHistory;
    private HistoryAdapter adapter;
    private List<Solve> solves = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewSolves);
        tvEmptyHistory = view.findViewById(R.id.tvEmptyHistory);
        MaterialButton btnClearHistory = view.findViewById(R.id.btnClearHistory);

        loadData();

        btnClearHistory.setOnClickListener(v -> clearAllHistory());

        return view;
    }

    /**
     * Naloži podatke iz repozitorija in osveži prikaz v RecyclerView.
     */
    public void loadData() {
        if (getContext() == null) return;
        solves = SolveRepository.loadSolves(requireContext());
        if (solves == null) {
            solves = new ArrayList<>();
        }

        // Ustvarimo kopijo za prikaz v obratnem vrstnem redu (najnovejše na vrhu)
        List<Solve> displayList = new ArrayList<>(solves);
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
        solves = SolveRepository.loadSolves(requireContext());
        int actualIndex = solves.size() - 1 - position;
        if (actualIndex < 0 || actualIndex >= solves.size()) return;
        
        Solve s = solves.get(actualIndex);
        if (s.getPenalty() == Solve.Penalty.PLUS_2) {
            s.setPenalty(Solve.Penalty.NONE);
        } else {
            s.setPenalty(Solve.Penalty.PLUS_2);
        }
        SolveRepository.saveSolves(requireContext(), solves);
        loadData();
    }

    @Override
    public void onPenaltyDnf(int position) {
        if (getContext() == null) return;
        solves = SolveRepository.loadSolves(requireContext());
        int actualIndex = solves.size() - 1 - position;
        if (actualIndex < 0 || actualIndex >= solves.size()) return;
        
        Solve s = solves.get(actualIndex);
        if (s.getPenalty() == Solve.Penalty.DNF) {
            s.setPenalty(Solve.Penalty.NONE);
        } else {
            s.setPenalty(Solve.Penalty.DNF);
        }
        SolveRepository.saveSolves(requireContext(), solves);
        loadData();
    }

    @Override
    public void onDelete(int position) {
        if (getContext() == null) return;
        solves = SolveRepository.loadSolves(requireContext());
        int actualIndex = solves.size() - 1 - position;
        if (actualIndex < 0 || actualIndex >= solves.size()) return;
        
        solves.remove(actualIndex);
        SolveRepository.saveSolves(requireContext(), solves);
        loadData();
        Toast.makeText(requireContext(), "Rešitev izbrisana", Toast.LENGTH_SHORT).show();
    }

    private void clearAllHistory() {
        if (getContext() == null) return;
        solves = SolveRepository.loadSolves(requireContext());
        if (solves == null || solves.isEmpty()) return;
        solves.clear();
        SolveRepository.saveSolves(requireContext(), solves);
        loadData();
        Toast.makeText(requireContext(), "Zgodovina je bila očiščena", Toast.LENGTH_SHORT).show();
    }
}
