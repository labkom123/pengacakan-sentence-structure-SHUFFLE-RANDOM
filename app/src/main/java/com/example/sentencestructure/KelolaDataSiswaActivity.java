package com.example.sentencestructure;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class KelolaDataSiswaActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button btnTambahSiswa;
    private Spinner spinnerFilter;
    private ArrayList<Siswa> siswaList = new ArrayList<>();
    private ArrayList<Siswa> fullSiswaList = new ArrayList<>();
    private SiswaAdapter adapter;
    private SharedPreferences prefs;

    private static final String PREFS_NAME = "siswa_prefs";
    private static final String KEY_DATA = "data_siswa";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola_data_siswa);

        recyclerView = findViewById(R.id.recyclerViewSiswa);
        btnTambahSiswa = findViewById(R.id.btnTambahSiswa);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        ImageButton btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> onBackPressed());

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadData();

        adapter = new SiswaAdapter(siswaList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnTambahSiswa.setOnClickListener(v -> showTambahDialog());

        spinnerFilter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                filterList();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void showTambahDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_tambah_siswa, null);
        EditText edtNis = view.findViewById(R.id.edtNis);
        EditText edtUsername = view.findViewById(R.id.edtUsername);
        EditText edtKelas = view.findViewById(R.id.edtKelas);

        new AlertDialog.Builder(this)
                .setTitle("Tambah Siswa")
                .setView(view)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String nis = edtNis.getText().toString().trim();
                    String username = edtUsername.getText().toString().trim();
                    String kelas = edtKelas.getText().toString().trim();

                    if (nis.isEmpty() || username.isEmpty() || kelas.isEmpty()) {
                        Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (Siswa s : fullSiswaList) {
                        if (s.getNis().equalsIgnoreCase(nis)) {
                            Toast.makeText(this, "NIS sudah digunakan", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }

                    Siswa siswa = new Siswa(nis, username, kelas);
                    siswaList.add(siswa);
                    fullSiswaList.add(siswa);
                    saveData();
                    refreshSpinner();
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Siswa ditambahkan", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    public void showEditDialog(Siswa siswa) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_tambah_siswa, null);
        EditText edtNis = view.findViewById(R.id.edtNis);
        EditText edtUsername = view.findViewById(R.id.edtUsername);
        EditText edtKelas = view.findViewById(R.id.edtKelas);

        edtNis.setText(siswa.getNis());
        edtNis.setEnabled(false); // NIS tidak bisa diubah
        edtUsername.setText(siswa.getUsername());
        edtKelas.setText(siswa.getKelas());

        new AlertDialog.Builder(this)
                .setTitle("Edit Siswa")
                .setView(view)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    siswa.setUsername(edtUsername.getText().toString().trim());
                    siswa.setKelas(edtKelas.getText().toString().trim());
                    saveData();
                    refreshSpinner();
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Data diperbarui", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    public void showHapusDialog(Siswa siswa) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Siswa")
                .setMessage("Yakin ingin menghapus siswa ini?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    fullSiswaList.remove(siswa);
                    siswaList.remove(siswa);
                    saveData();
                    refreshSpinner();
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Data dihapus", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void loadData() {
        String json = prefs.getString(KEY_DATA, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<Siswa>>() {}.getType();
            fullSiswaList = new Gson().fromJson(json, type);
            siswaList = new ArrayList<>(fullSiswaList);
        }
        refreshSpinner();
    }

    private void saveData() {
        String json = new Gson().toJson(fullSiswaList);
        prefs.edit().putString(KEY_DATA, json).apply();
    }

    private void refreshSpinner() {
        Set<String> kelasSet = new HashSet<>();
        for (Siswa siswa : fullSiswaList) {
            kelasSet.add(siswa.getKelas());
        }

        ArrayList<String> kelasOptions = new ArrayList<>(kelasSet);
        kelasOptions.add(0, "Semua");

        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(
                this,
                R.layout.spinner_selected_item,
                kelasOptions
        );
        adapterSpinner.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerFilter.setAdapter(adapterSpinner);
    }

    private void filterList() {
        String selectedKelas = spinnerFilter.getSelectedItem() != null
                ? spinnerFilter.getSelectedItem().toString()
                : "Semua";

        siswaList.clear();
        for (Siswa siswa : fullSiswaList) {
            if (selectedKelas.equals("Semua") || siswa.getKelas().equalsIgnoreCase(selectedKelas)) {
                siswaList.add(siswa);
            }
        }
        adapter.notifyDataSetChanged();
    }
}
