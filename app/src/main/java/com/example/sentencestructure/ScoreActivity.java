package com.example.sentencestructure;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class ScoreActivity extends AppCompatActivity {

    private TextView textFinalScore;
    private Button btnTryAgain, btnScoreHistory;
    private ImageButton btnBack;

    private FirebaseAuth mAuth;

    private boolean isSavingScore = true;

    private static final String QUIZ_URL = "https://example.com/sentence-quiz";
    private static final String DATABASE_URL = "https://sentencestructure123-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);

        initViews();
        mAuth = FirebaseAuth.getInstance();

        FirebaseUser firebaseUser = mAuth.getCurrentUser();
        if (firebaseUser == null) {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = firebaseUser.getUid();
        String email = firebaseUser.getEmail();
        int score = getIntent().getIntExtra("score", 0);
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        fetchUserData(uid, email, score, timestamp);

        btnTryAgain.setOnClickListener(v -> {
            startActivity(new Intent(this, QuizActivity.class));
            finish();
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void initViews() {
        textFinalScore = findViewById(R.id.textFinalScore);
        btnTryAgain = findViewById(R.id.btnTryAgain);
        btnScoreHistory = findViewById(R.id.btnScoreHistory);
        btnBack = findViewById(R.id.btnBack);

        textFinalScore.setVisibility(View.GONE);
        btnTryAgain.setVisibility(View.GONE);
        btnScoreHistory.setVisibility(View.GONE);
    }

    private void fetchUserData(String uid, String email, int score, String timestamp) {
        DatabaseReference userRef = FirebaseDatabase.getInstance(DATABASE_URL)
                .getReference("users")
                .child(uid);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(ScoreActivity.this, "Data pengguna tidak ditemukan", Toast.LENGTH_SHORT).show();
                    return;
                }

                String name = snapshot.child("name").getValue(String.class);
                String kelas = snapshot.child("kelas").getValue(String.class);
                String role = snapshot.child("role").getValue(String.class);

                if (name == null) name = "Tidak diketahui";
                if (kelas == null) kelas = "Tidak diketahui";
                if (role == null) role = "siswa";

                if (role.equalsIgnoreCase("admin")) {
                    startActivity(new Intent(ScoreActivity.this, ScoreHistoryActivity.class));
                    finish();
                } else {
                    showScore(score);
                    saveStudentScore(uid, name, email, kelas, score, timestamp);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ScoreActivity.this, "Gagal mengambil data pengguna", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showScore(int score) {
        textFinalScore.setText("Your Score: " + score + "/100");
        textFinalScore.setVisibility(View.VISIBLE);
        btnTryAgain.setVisibility(View.VISIBLE);
        btnScoreHistory.setVisibility(View.VISIBLE);

        btnScoreHistory.setOnClickListener(v -> {
            if (isSavingScore) {
                Toast.makeText(this, "Menyimpan skor... mohon tunggu", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(ScoreActivity.this, ScoreHistoryActivity.class));
            }
        });
    }

    private void saveStudentScore(String uid, String name, String email, String kelas, int score, String timestamp) {
        DatabaseReference userScoreRef = FirebaseDatabase.getInstance(DATABASE_URL)
                .getReference("users")
                .child(uid)
                .child("score_history")
                .child(timestamp);

        HashMap<String, Object> scoreData = new HashMap<>();
        scoreData.put("score", score);
        scoreData.put("url", QUIZ_URL);
        scoreData.put("timestamp", timestamp);

        userScoreRef.setValue(scoreData)
                .addOnSuccessListener(aVoid -> saveGlobalScore(uid, name, email, kelas, score, timestamp))
                .addOnFailureListener(e -> {
                    isSavingScore = false;
                    // Tidak menampilkan toast di sini untuk menghindari notifikasi tidak penting
                });
    }

    private void saveGlobalScore(String uid, String name, String email, String kelas, int score, String timestamp) {
        DatabaseReference globalScoreRef = FirebaseDatabase.getInstance(DATABASE_URL)
                .getReference("all_scores")
                .child(timestamp);

        HashMap<String, Object> globalData = new HashMap<>();
        globalData.put("uid", uid);
        globalData.put("name", name);
        globalData.put("email", email);
        globalData.put("kelas", kelas);
        globalData.put("score", score);
        globalData.put("url", QUIZ_URL);
        globalData.put("timestamp", timestamp);

        globalScoreRef.setValue(globalData)
                .addOnSuccessListener(aVoid -> {
                    isSavingScore = false;
                    Toast.makeText(ScoreActivity.this, "Skor berhasil disimpan", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    isSavingScore = false;
                    // Tidak menampilkan toast agar tidak mengganggu UX
                });
    }
}
