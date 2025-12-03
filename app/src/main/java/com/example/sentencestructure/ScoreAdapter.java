package com.example.sentencestructure;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ScoreAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final List<ScoreEntry> scoreList;
    private final boolean isAdmin;

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_ITEM = 1;

    public ScoreAdapter(List<ScoreEntry> scoreList, boolean isAdmin) {
        this.scoreList = scoreList;
        this.isAdmin = isAdmin;
    }

    @Override
    public int getItemCount() {
        if (scoreList == null) return 0;
        return isAdmin ? scoreList.size() + 1 : scoreList.size(); // Tambah 1 jika admin (header)
    }

    @Override
    public int getItemViewType(int position) {
        return isAdmin && position == 0 ? VIEW_TYPE_HEADER : VIEW_TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADER) {
            View view = inflater.inflate(R.layout.item_score_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            int layoutId = isAdmin ? R.layout.item_score_table : R.layout.item_score;
            View view = inflater.inflate(layoutId, parent, false);
            return new ScoreViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof ScoreViewHolder) {
            ScoreEntry entry = scoreList.get(isAdmin ? position - 1 : position);

            ScoreViewHolder viewHolder = (ScoreViewHolder) holder;

            if (isAdmin) {
                // Tabel tanpa label
                viewHolder.nameTextView.setText(safe(entry.getName()));
                viewHolder.kelasTextView.setText(cleanKelas(entry.getKelas()));
                viewHolder.scoreTextView.setText(String.valueOf(entry.getScore()));
                viewHolder.timestampTextView.setText(safe(entry.getTimestamp()));
            } else {
                // Tampilan siswa dengan label
                viewHolder.nameTextView.setText("Nama: " + safe(entry.getName()));
                viewHolder.kelasTextView.setText("Kelas: " + cleanKelas(entry.getKelas()));
                viewHolder.scoreTextView.setText("Skor: " + entry.getScore());
                viewHolder.timestampTextView.setText("Waktu: " + safe(entry.getTimestamp()));
            }
        }
    }

    // ViewHolder untuk baris data
    public static class ScoreViewHolder extends RecyclerView.ViewHolder {
        final TextView nameTextView, kelasTextView, scoreTextView, timestampTextView;

        public ScoreViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.textName);
            kelasTextView = itemView.findViewById(R.id.textKelas);
            scoreTextView = itemView.findViewById(R.id.textScore);
            timestampTextView = itemView.findViewById(R.id.textTimestamp);
        }
    }

    // ViewHolder untuk header (admin)
    public static class HeaderViewHolder extends RecyclerView.ViewHolder {
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }

    private static String safe(String value) {
        return value != null && !value.trim().isEmpty() ? value : "-";
    }

    private static String cleanKelas(String rawKelas) {
        if (rawKelas == null || rawKelas.trim().isEmpty()) return "-";
        rawKelas = rawKelas.trim();
        if (rawKelas.toLowerCase().startsWith("kelas")) {
            rawKelas = rawKelas.substring(5).trim();
        }
        return rawKelas;
    }
}
