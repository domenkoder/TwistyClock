package com.domenkoder.twistyclock.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.domenkoder.twistyclock.R;
import com.domenkoder.twistyclock.model.Solve;
import com.google.android.material.button.MaterialButton;

import java.util.List;

/**
 * Adapter za prikaz zgodovine rešitev v RecyclerView-ju.
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.SolveViewHolder> {

    public interface OnSolveActionListener {
        void onPenaltyPlus2(int position);
        void onPenaltyDnf(int position);
        void onDelete(int position);
    }

    private List<Solve> solves;
    private OnSolveActionListener listener;

    public HistoryAdapter(List<Solve> solves, OnSolveActionListener listener) {
        this.solves = solves;
        this.listener = listener;
    }

    public void setSolves(List<Solve> solves) {
        this.solves = solves;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SolveViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_solve, parent, false);
        return new SolveViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SolveViewHolder holder, int position) {
        Solve solve = solves.get(position);
        int solveNumber = solves.size() - position; // Najnovejša rešitev ima najvišjo številko ali obratno
        holder.tvSolveNumber.setText("#" + solveNumber);
        holder.tvSolveTime.setText(solve.getFormattedTime());
        holder.tvSolveScramble.setText(solve.getScramble());

        // Označi aktivne gumbe glede na kazen (+2 ali DNF)
        if (solve.getPenalty() == Solve.Penalty.PLUS_2) {
            holder.btnPlus2.setBackgroundColor(0xFF6200EE);
            holder.btnPlus2.setTextColor(0xFFFFFFFF);
        } else {
            holder.btnPlus2.setBackgroundColor(0x00000000);
            holder.btnPlus2.setTextColor(0xFF6200EE);
        }

        if (solve.getPenalty() == Solve.Penalty.DNF) {
            holder.btnDnf.setBackgroundColor(0xFFB00020);
            holder.btnDnf.setTextColor(0xFFFFFFFF);
        } else {
            holder.btnDnf.setBackgroundColor(0x00000000);
            holder.btnDnf.setTextColor(0xFFB00020);
        }

        holder.btnPlus2.setOnClickListener(v -> {
            if (listener != null) listener.onPenaltyPlus2(position);
        });

        holder.btnDnf.setOnClickListener(v -> {
            if (listener != null) listener.onPenaltyDnf(position);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(position);
        });
    }

    @Override
    public int getItemCount() {
        return solves != null ? solves.size() : 0;
    }

    static class SolveViewHolder extends RecyclerView.ViewHolder {
        TextView tvSolveNumber, tvSolveTime, tvSolveScramble;
        MaterialButton btnPlus2, btnDnf;
        ImageButton btnDelete;

        public SolveViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSolveNumber = itemView.findViewById(R.id.tvSolveNumber);
            tvSolveTime = itemView.findViewById(R.id.tvSolveTime);
            tvSolveScramble = itemView.findViewById(R.id.tvSolveScramble);
            btnPlus2 = itemView.findViewById(R.id.btnPlus2);
            btnDnf = itemView.findViewById(R.id.btnDnf);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
