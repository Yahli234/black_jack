package com.example.black_jack;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ScoreAdapter extends RecyclerView.Adapter<ScoreAdapter.VH> {

    private final ArrayList<ScoreItem> items;

    public ScoreAdapter(ArrayList<ScoreItem> items) {
        this.items = items;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvResult, tvTotals, tvTime;
        VH(View v) {
            super(v);
            tvResult = v.findViewById(R.id.tvResult);
            tvTotals = v.findViewById(R.id.tvTotals);
            tvTime = v.findViewById(R.id.tvTime);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_score, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        ScoreItem it = items.get(pos);
        h.tvResult.setText(it.result);
        h.tvTotals.setText("P: " + it.playerTotal + " | D: " + it.dealerTotal);

        String time = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(new Date(it.createdAt));
        h.tvTime.setText(time);
    }

    @Override public int getItemCount() { return items.size(); }
}
