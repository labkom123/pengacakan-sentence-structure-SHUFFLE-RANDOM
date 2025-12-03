package com.example.sentencestructure;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class DashboardActivity extends AppCompatActivity {

    Button btnSub1, btnSub2, btnSub3, btnSub4;
    Button btnManageQuestions, btnDataSiswa, btnLogout;
    String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Ambil role dari Intent
        role = getIntent().getStringExtra("user_role");

        // Jika role tidak ada di Intent, coba ambil dari SharedPreferences
        if (role == null) {
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            role = prefs.getString("user_role", null);
        }

        // Jika tetap null, kembalikan ke login
        if (role == null) {
            startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
            finish();
            return;
        }

        Log.d("DashboardActivity", "User role: " + role); // Debug role
        initializeUI();
    }

    private void initializeUI() {
        setContentView(R.layout.activity_dashboard);

        // Inisialisasi tombol
        btnSub1 = findViewById(R.id.btnSub1);
        btnSub2 = findViewById(R.id.btnSub2);
        btnSub3 = findViewById(R.id.btnSub3);
        btnSub4 = findViewById(R.id.btnSub4);
        btnManageQuestions = findViewById(R.id.btnManageQuestions);
        btnDataSiswa = findViewById(R.id.btnDataSiswa);
        btnLogout = findViewById(R.id.btnLogout);

        // Aksi tombol navigasi
        btnSub1.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, StudyActivity.class);
            intent.putExtra("user_role", role);
            startActivity(intent);
        });

        btnSub2.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, QuizActivity.class);
            startActivity(intent);
        });

        btnSub3.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ScoreHistoryActivity.class);
            startActivity(intent);
        });

        btnSub4.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        btnManageQuestions.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ManageQuizActivity.class);
            intent.putExtra("user_role", role);
            startActivity(intent);
        });

        btnDataSiswa.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, KelolaDataSiswaActivity.class);
            intent.putExtra("user_role", role);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(DashboardActivity.this)
                    .setTitle("Konfirmasi Logout")
                    .setMessage("Apakah Anda yakin ingin logout?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        FirebaseAuth.getInstance().signOut();
                        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                        prefs.edit().remove("user_role").apply();

                        Toast.makeText(DashboardActivity.this, "Logout berhasil", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Tidak", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        // Tampilkan tombol sesuai role
        if (role.equalsIgnoreCase("admin")) {
            btnManageQuestions.setVisibility(View.VISIBLE);
            btnDataSiswa.setVisibility(View.VISIBLE);
            btnSub2.setVisibility(View.GONE);
        } else if (role.equalsIgnoreCase("guru") || role.equalsIgnoreCase("teacher")) {
            btnManageQuestions.setVisibility(View.VISIBLE);
            btnDataSiswa.setVisibility(View.GONE);
            btnSub2.setVisibility(View.GONE);
        } else {
            // Untuk siswa
            btnManageQuestions.setVisibility(View.GONE);
            btnDataSiswa.setVisibility(View.GONE);
            btnSub2.setVisibility(View.VISIBLE);
        }
    }
}
