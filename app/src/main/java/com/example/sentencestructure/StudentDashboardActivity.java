package com.example.sentencestructure;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class StudentDashboardActivity extends AppCompatActivity {

    private Button btnSub1, btnSub2, btnSub3, btnSub4;
    private Button btnLogout, btnManageQuestions, btnDataSiswa;
    private FirebaseAuth mAuth;
    private DatabaseReference userRef;

    private static final String DATABASE_URL = "https://sentencestructure123-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser firebaseUser = mAuth.getCurrentUser();

        if (firebaseUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String uid = firebaseUser.getUid();
        FirebaseDatabase database = FirebaseDatabase.getInstance(DATABASE_URL);
        userRef = database.getReference("users").child(uid);

        userRef.child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String role = snapshot.getValue(String.class);
                if (role == null || (!role.equalsIgnoreCase("student") && !role.equalsIgnoreCase("siswa"))) {
                    Toast.makeText(StudentDashboardActivity.this, "Akses ditolak. Bukan akun siswa.", Toast.LENGTH_SHORT).show();
                    FirebaseAuth.getInstance().signOut();
                    startActivity(new Intent(StudentDashboardActivity.this, LoginActivity.class));
                    finish();
                } else {
                    saveUserRole(role.toLowerCase());
                    setupStudentDashboardUI();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(StudentDashboardActivity.this, "Gagal mengambil data pengguna: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void setupStudentDashboardUI() {
        setContentView(R.layout.activity_dashboard);

        // Inisialisasi tombol
        btnSub1 = findViewById(R.id.btnSub1);
        btnSub2 = findViewById(R.id.btnSub2);
        btnSub3 = findViewById(R.id.btnSub3);
        btnSub4 = findViewById(R.id.btnSub4);
        btnLogout = findViewById(R.id.btnLogout);
        btnManageQuestions = findViewById(R.id.btnManageQuestions);
        btnDataSiswa = findViewById(R.id.btnDataSiswa);

        // Sembunyikan fitur admin jika ada di layout
        if (btnManageQuestions != null) {
            btnManageQuestions.setVisibility(View.GONE);
        }
        if (btnDataSiswa != null) {
            btnDataSiswa.setVisibility(View.GONE);
        }

        btnSub1.setOnClickListener(v -> startActivity(new Intent(this, StudyActivity.class)));
        btnSub2.setOnClickListener(v -> startActivity(new Intent(this, QuizActivity.class)));
        btnSub3.setOnClickListener(v -> startActivity(new Intent(this, ScoreHistoryActivity.class)));
        btnSub4.setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(StudentDashboardActivity.this)
                    .setTitle("Konfirmasi Logout")
                    .setMessage("Apakah Anda yakin ingin logout?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        FirebaseAuth.getInstance().signOut();
                        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                        prefs.edit().remove("user_role").apply();

                        Toast.makeText(StudentDashboardActivity.this, "Logout berhasil", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(StudentDashboardActivity.this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Tidak", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    private void saveUserRole(String role) {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        prefs.edit().putString("user_role", role).apply();
    }

    public void onBackClicked(View view) {
        finish();
    }
}
