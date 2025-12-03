package com.example.sentencestructure;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class ScoreHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ScoreAdapter scoreAdapter;
    private final List<ScoreEntry> scoreList = new ArrayList<>();
    private boolean isAdmin = false;

    private static final String DATABASE_URL = "https://sentencestructure123-default-rtdb.asia-southeast1.firebasedatabase.app/";
    private static final String TAG = "ScoreHistoryActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score_history);

        recyclerView = findViewById(R.id.recyclerViewScores);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        scoreAdapter = new ScoreAdapter(scoreList, isAdmin); // default awal, nanti diupdate
        recyclerView.setAdapter(scoreAdapter);

        loadUserAndScores();
    }

    private void loadUserAndScores() {
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser == null) {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = firebaseUser.getUid();
        DatabaseReference userRef = FirebaseDatabase.getInstance(DATABASE_URL)
                .getReference("users")
                .child(uid);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String role = snapshot.child("role").getValue(String.class);
                if (role == null) role = "siswa";

                isAdmin = role.equals("admin");
                scoreAdapter = new ScoreAdapter(scoreList, isAdmin);
                recyclerView.setAdapter(scoreAdapter);

                if (isAdmin) {
                    loadAllScores();
                } else {
                    String name = snapshot.child("name").getValue(String.class);
                    String kelas = snapshot.child("kelas").getValue(String.class);
                    if (name == null) name = "Tidak diketahui";
                    if (kelas == null) kelas = "Tidak diketahui";

                    loadStudentScores(uid, name, kelas);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ScoreHistoryActivity.this, "Gagal memuat data pengguna", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "onCancelled: ", error.toException());
            }
        });
    }

    private void loadStudentScores(String uid, String name, String kelas) {
        DatabaseReference scoresRef = FirebaseDatabase.getInstance(DATABASE_URL)
                .getReference("all_scores");

        scoresRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                scoreList.clear();
                for (DataSnapshot scoreSnapshot : snapshot.getChildren()) {
                    String entryUid = scoreSnapshot.child("uid").getValue(String.class);
                    if (!uid.equals(entryUid)) continue;

                    Integer score = scoreSnapshot.child("score").getValue(Integer.class);
                    String timestampValue = scoreSnapshot.child("timestamp").getValue(String.class);

                    if (score != null && timestampValue != null && !timestampValue.trim().isEmpty()) {
                        String formattedTime = formatTimestamp(timestampValue);
                        scoreList.add(new ScoreEntry(name, kelas, score, formattedTime));
                    }
                }

                sortAndDisplay();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ScoreHistoryActivity.this, "Gagal memuat skor siswa", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "loadStudentScores error: ", error.toException());
            }
        });
    }

    private void loadAllScores() {
        DatabaseReference scoresRef = FirebaseDatabase.getInstance(DATABASE_URL)
                .getReference("all_scores");

        scoresRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                scoreList.clear();
                for (DataSnapshot scoreSnapshot : snapshot.getChildren()) {
                    String name = scoreSnapshot.child("name").getValue(String.class);
                    String kelas = scoreSnapshot.child("kelas").getValue(String.class);
                    Integer score = scoreSnapshot.child("score").getValue(Integer.class);
                    String timestampValue = scoreSnapshot.child("timestamp").getValue(String.class);

                    if (score != null && timestampValue != null && !timestampValue.trim().isEmpty()) {
                        if (name == null) name = "Tidak diketahui";
                        if (kelas == null) kelas = "Tidak diketahui";

                        String formattedTime = formatTimestamp(timestampValue);
                        scoreList.add(new ScoreEntry(name, kelas, score, formattedTime));
                    }
                }

                sortAndDisplay();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ScoreHistoryActivity.this, "Gagal memuat semua skor", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "loadAllScores error: ", error.toException());
            }
        });
    }

    private String formatTimestamp(String rawTimestamp) {
        try {
            SimpleDateFormat firebaseFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date date = firebaseFormat.parse(rawTimestamp);
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID"));
            return outputFormat.format(date);
        } catch (ParseException e) {
            Log.e(TAG, "Gagal format timestamp: " + rawTimestamp, e);
            return "Waktu tidak valid";
        }
    }

    private void sortAndDisplay() {
        Collections.sort(scoreList, (o1, o2) -> o2.getTimestamp().compareTo(o1.getTimestamp()));
        scoreAdapter.notifyDataSetChanged();
    }

    public void onBackClicked(View view) {
        finish();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
