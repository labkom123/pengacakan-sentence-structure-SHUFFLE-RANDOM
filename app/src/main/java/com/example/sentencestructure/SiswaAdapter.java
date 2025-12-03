package com.example.sentencestructure;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SiswaAdapter extends RecyclerView.Adapter<SiswaAdapter.ViewHolder> {

    private ArrayList<Siswa> siswaList;
    private KelolaDataSiswaActivity activity;

    public SiswaAdapter(ArrayList<Siswa> siswaList, KelolaDataSiswaActivity activity) {
        this.siswaList = siswaList;
        this.activity = activity;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_siswa, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Siswa siswa = siswaList.get(position);

        holder.tvNis.setText(siswa.getNis());
        holder.tvNama.setText(siswa.getUsername());
        holder.tvKelas.setText(siswa.getKelas());

        holder.btnEdit.setOnClickListener(v -> activity.showEditDialog(siswa));
        holder.btnDelete.setOnClickListener(v -> activity.showHapusDialog(siswa));
    }

    @Override
    public int getItemCount() {
        return siswaList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNis, tvNama, tvKelas;
        ImageButton btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNis = itemView.findViewById(R.id.tvNis);
            tvNama = itemView.findViewById(R.id.tvUsername);
            tvKelas = itemView.findViewById(R.id.tvKelas);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
