package com.example.sentencestructure;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class StudyActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private static final String PREFS_NAME = "user_prefs";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_MATERI_LIST = "materi_list";

    private RecyclerView recyclerView;
    private MaterialAdapter adapter;
    private ArrayList<MateriModel> materiList;
    private boolean isAdmin = false;
    private TextToSpeech tts;
    private boolean isSpeaking = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_study);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        tts = new TextToSpeech(this, this);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String role = prefs.getString(KEY_USER_ROLE, "student");
        isAdmin = role != null && (role.equalsIgnoreCase("admin") || role.equalsIgnoreCase("guru") || role.equalsIgnoreCase("teacher"));

        materiList = loadMateriList();
        if (materiList == null || materiList.isEmpty()) {
            initializeDefaultMaterials();
        }

        adapter = new MaterialAdapter(
                materiList,
                isAdmin,
                this::showEditDialog,
                this::deleteMateri,
                materi -> {
                    if (!isSpeaking) speakOut(materi.getIntroduction());
                    else stopSpeaking();
                }
        );

        recyclerView.setAdapter(adapter);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        ImageButton btnAdd = findViewById(R.id.btnAddMateri);
        btnAdd.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        btnAdd.setOnClickListener(v -> showAddDialog());
    }

    private void initializeDefaultMaterials() {
        materiList = new ArrayList<>();

        materiList.add(new MateriModel("1", "Basic Sentence Structure (Rumus)",
                "Rumus dasar kalimat bahasa Inggris:\n\n" +
                        "\u27a1\ufe0f Subject + Verb + Object (S + V + O)\n\n" +
                        "Contoh:\n- She reads a book.\n- They play football."));

        materiList.add(new MateriModel("2", "Simple Sentence",
                "**Penjelasan:**\nSimple sentence hanya memiliki satu independent clause.\n\n" +
                        "**Contoh:**\n- I study every day.\n- He sleeps early."));

        materiList.add(new MateriModel("3", "Compound Sentence",
                "**Penjelasan:**\nMenggabungkan dua independent clause dengan coordinating conjunction (for, and, nor, but, or, yet, so).\n\n" +
                        "**Contoh:**\n- I wanted to sleep, but I had homework.\n- She cooked dinner and he cleaned the dishes."));

        materiList.add(new MateriModel("4", "Complex Sentence",
                "**Penjelasan:**\nGabungan antara satu independent clause dan satu atau lebih dependent clause.\n\n" +
                        "**Contoh:**\n- Although it was raining, we went outside.\n- She smiled when she saw the gift."));

        materiList.add(new MateriModel("5", "Compound-Complex Sentence",
                "**Penjelasan:**\nKombinasi antara compound dan complex sentence.\n\n" +
                        "**Contoh:**\n- Although he was tired, he finished the project, and he submitted it on time."));

        saveMateriList(materiList);
    }

    private void showAddDialog() {
        final EditText inputTitle = new EditText(this);
        inputTitle.setHint("Material title");

        final EditText inputContent = new EditText(this);
        inputContent.setHint("Material content");
        inputContent.setMinLines(3);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        layout.addView(inputTitle);
        layout.addView(inputContent);

        new AlertDialog.Builder(this)
                .setTitle("Add Material")
                .setView(layout)
                .setPositiveButton("Add", (dialog, which) -> {
                    String title = inputTitle.getText().toString().trim();
                    String content = inputContent.getText().toString().trim();
                    if (!title.isEmpty() && !content.isEmpty()) {
                        String newId = String.valueOf(System.currentTimeMillis());
                        MateriModel newMateri = new MateriModel(newId, title, content);
                        materiList.add(newMateri);
                        adapter.notifyItemInserted(materiList.size() - 1);
                        saveMateriList(materiList);
                        Toast.makeText(this, "Material added successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Title and content cannot be empty", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditDialog(MateriModel materi) {
        final EditText inputTitle = new EditText(this);
        inputTitle.setText(materi.getTitle());

        final EditText inputContent = new EditText(this);
        inputContent.setText(materi.getIntroduction());
        inputContent.setMinLines(3);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);
        layout.addView(inputTitle);
        layout.addView(inputContent);

        new AlertDialog.Builder(this)
                .setTitle("Update Material")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newTitle = inputTitle.getText().toString().trim();
                    String newContent = inputContent.getText().toString().trim();
                    if (!newTitle.isEmpty() && !newContent.isEmpty()) {
                        materi.setTitle(newTitle);
                        materi.setIntroduction(newContent);
                        adapter.notifyDataSetChanged();
                        saveMateriList(materiList);
                        Toast.makeText(this, "Material updated successfully!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Title and content cannot be empty", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteMateri(MateriModel materi) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Deletion")
                .setMessage("Are you sure you want to delete this material?\n\n\"" + materi.getTitle() + "\"")
                .setPositiveButton("Yes, Delete", (dialog, which) -> {
                    materiList.remove(materi);
                    adapter.notifyDataSetChanged();
                    saveMateriList(materiList);
                    Toast.makeText(this, "Material deleted successfully!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS && tts != null) {
            tts.setLanguage(Locale.US);
            tts.setOnUtteranceCompletedListener(utteranceId -> runOnUiThread(() -> isSpeaking = false));
        }
    }

    private void speakOut(String text) {
        if (tts != null && !isSpeaking) {
            HashMap<String, String> params = new HashMap<>();
            params.put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "utteranceId");
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, params);
            isSpeaking = true;
        }
    }

    private void stopSpeaking() {
        if (tts != null && tts.isSpeaking()) {
            tts.stop();
            isSpeaking = false;
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    private void saveMateriList(ArrayList<MateriModel> list) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putString(KEY_MATERI_LIST, new Gson().toJson(list)).apply();
    }

    private ArrayList<MateriModel> loadMateriList() {
        String json = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getString(KEY_MATERI_LIST, null);
        if (json == null) return null;
        Type type = new TypeToken<ArrayList<MateriModel>>() {}.getType();
        return new Gson().fromJson(json, type);
    }
}
