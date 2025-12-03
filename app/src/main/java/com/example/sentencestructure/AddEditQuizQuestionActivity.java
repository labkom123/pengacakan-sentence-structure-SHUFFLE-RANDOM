package com.example.sentencestructure;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.util.*;

public class AddEditQuizQuestionActivity extends AppCompatActivity {

    private EditText etWords;
    private Button btnSave, btnCancel;

    private DatabaseReference quizRef;

    private String mode;
    private String questionId;
    private List<String> originalWords;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_quiz);

        etWords = findViewById(R.id.etWords);
        btnSave = findViewById(R.id.btnSaveQuiz);
        btnCancel = findViewById(R.id.btnCancelQuiz);

        quizRef = FirebaseDatabase.getInstance()
                .getReference("quiz_questions");

        mode = getIntent().getStringExtra("mode");
        if ("edit".equals(mode)) {
            questionId = getIntent().getStringExtra("questionId");
            originalWords = getIntent().getStringArrayListExtra("words");
            if (originalWords != null) {
                etWords.setText(String.join(" ", originalWords));
            }
        }

        btnSave.setOnClickListener(v -> saveQuestion());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveQuestion() {
        String wordsInput = etWords.getText().toString().trim();
        if (TextUtils.isEmpty(wordsInput)) {
            etWords.setError("Masukkan kata-kata soal");
            return;
        }

        List<String> wordsList = Arrays.asList(wordsInput.split("\\s+"));
        if (wordsList.size() < 2) {
            etWords.setError("Soal harus terdiri dari minimal 2 kata");
            return;
        }

        if ("add".equals(mode)) {
            String newId = quizRef.push().getKey();
            if (newId == null) {
                Toast.makeText(this, "Gagal membuat soal baru", Toast.LENGTH_SHORT).show();
                return;
            }
            Map<String, Object> data = new HashMap<>();
            data.put("words", wordsList);
            quizRef.child(newId).setValue(data).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Soal berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Gagal menambahkan soal", Toast.LENGTH_SHORT).show();
                }
            });
        } else if ("edit".equals(mode)) {
            if (questionId == null) {
                Toast.makeText(this, "ID soal tidak ditemukan", Toast.LENGTH_SHORT).show();
                return;
            }
            Map<String, Object> data = new HashMap<>();
            data.put("words", wordsList);
            quizRef.child(questionId).updateChildren(data).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(this, "Soal berhasil diperbarui", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Gagal memperbarui soal", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}
