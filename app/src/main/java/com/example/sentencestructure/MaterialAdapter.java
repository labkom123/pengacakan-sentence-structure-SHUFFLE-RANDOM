package com.example.sentencestructure;

import android.os.Build;
import android.text.Html;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.ViewHolder> {

    private final ArrayList<MateriModel> materiList;
    private final boolean isAdmin;
    private final OnEditClickListener editClickListener;
    private final OnDeleteClickListener deleteClickListener;
    private final OnPlayClickListener playClickListener;

    // Interface untuk aksi
    public interface OnEditClickListener {
        void onEditClick(MateriModel materi);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(MateriModel materi);
    }

    public interface OnPlayClickListener {
        void onPlayClick(MateriModel materi);
    }

    // Konstruktor
    public MaterialAdapter(ArrayList<MateriModel> materiList,
                           boolean isAdmin,
                           OnEditClickListener editClickListener,
                           OnDeleteClickListener deleteClickListener,
                           OnPlayClickListener playClickListener) {
        this.materiList = materiList;
        this.isAdmin = isAdmin;
        this.editClickListener = editClickListener;
        this.deleteClickListener = deleteClickListener;
        this.playClickListener = playClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_material, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MateriModel materi = materiList.get(position);

        // Set judul
        String title = materi.getTitle();
        holder.tvTitle.setText(!TextUtils.isEmpty(title) ? title : "(No Title)");

        // Set konten (format HTML)
        String content = materi.getIntroduction();
        if (!TextUtils.isEmpty(content)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                holder.tvIntro.setText(Html.fromHtml(content.trim(), Html.FROM_HTML_MODE_COMPACT));
            } else {
                holder.tvIntro.setText(Html.fromHtml(content.trim()));
            }
        } else {
            holder.tvIntro.setText("(No content)");
        }

        // Tampilkan tombol edit/delete hanya untuk admin
        holder.btnEdit.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        holder.btnDelete.setVisibility(isAdmin ? View.VISIBLE : View.GONE);

        // Listener tombol
        holder.btnEdit.setOnClickListener(v -> {
            if (editClickListener != null) editClickListener.onEditClick(materi);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) deleteClickListener.onDeleteClick(materi);
        });

        holder.btnPlay.setOnClickListener(v -> {
            if (playClickListener != null) playClickListener.onPlayClick(materi);
        });
    }

    @Override
    public int getItemCount() {
        return materiList.size();
    }

    // ViewHolder untuk setiap item
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvIntro;
        ImageButton btnEdit, btnDelete, btnPlay;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvIntro = itemView.findViewById(R.id.tvIntro);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnPlay = itemView.findViewById(R.id.btnPlay);
        }
    }
}
