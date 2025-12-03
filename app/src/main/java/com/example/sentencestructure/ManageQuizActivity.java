package com.example.sentencestructure;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.FirebaseApp;
import com.google.firebase.database.*;

import java.util.*;

public class ManageQuizActivity extends AppCompatActivity {

    private EditText editWords;
    private Button btnAdd;
    private ListView listView;
    private ImageButton btnBack;

    private QuestionAdapter adapter;
    private final List<Map<String, Object>> questionList = new ArrayList<>();
    private final Map<String, List<String>> idToWordsMap = new HashMap<>();
    private DatabaseReference quizRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_quiz);

        try {
            FirebaseApp.initializeApp(this);
            quizRef = FirebaseDatabase
                    .getInstance("https://sentencestructure123-default-rtdb.asia-southeast1.firebasedatabase.app/")
                    .getReference("sentence_structure_questions");
        } catch (Exception e) {
            Log.e("ManageQuizActivity", "Firebase initialization error: " + e.getMessage(), e);
            Toast.makeText(this, "Firebase initialization failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        editWords = findViewById(R.id.editWords);
        btnAdd = findViewById(R.id.btnAdd);
        listView = findViewById(R.id.listView);
        btnBack = findViewById(R.id.btnBack);

        adapter = new QuestionAdapter(this, questionList);
        listView.setAdapter(adapter);

        loadQuestions();

        btnAdd.setOnClickListener(v -> addQuestion());
        btnBack.setOnClickListener(v -> finish());

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Map<String, Object> selectedQuestion = questionList.get(position);
            String selectedKey = (String) selectedQuestion.get("key");
            showEditDeleteDialog(selectedKey);
        });
    }

    private void loadQuestions() {
        if (quizRef == null) {
            Toast.makeText(this, "Firebase Database reference is null.", Toast.LENGTH_SHORT).show();
            return;
        }

        quizRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    questionList.clear();
                    idToWordsMap.clear();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        String key = child.getKey();
                        List<String> words = new ArrayList<>();
                        DataSnapshot wordsSnapshot = child.child("words");
                        if (wordsSnapshot.exists() && wordsSnapshot.hasChildren()) {
                            for (DataSnapshot wordSnap : wordsSnapshot.getChildren()) {
                                String word = wordSnap.getValue(String.class);
                                if (word != null) {
                                    words.add(word);
                                }
                            }
                        }
                        idToWordsMap.put(key, words);

                        Map<String, Object> questionMap = new HashMap<>();
                        questionMap.put("key", key);
                        questionMap.put("question", String.join(" ", words));
                        questionList.add(questionMap);
                    }
                    runOnUiThread(() -> adapter.notifyDataSetChanged());
                } catch (Exception e) {
                    Log.e("ManageQuizActivity", "Error in onDataChange: " + e.getMessage(), e);
                    Toast.makeText(ManageQuizActivity.this, "Gagal memuat data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("ManageQuizActivity", "DatabaseError: " + error.getMessage());
                Toast.makeText(ManageQuizActivity.this, "Gagal memuat data (Database Error): " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addQuestion() {
        String input = editWords.getText().toString().trim();
        if (input.isEmpty()) {
            Toast.makeText(this, "Masukkan kata-kata terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> words = Arrays.asList(input.split("\\s+"));
        Map<String, Object> data = new HashMap<>();
        data.put("words", words);

        quizRef.push().setValue(data)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Qustion added successfully!", Toast.LENGTH_SHORT).show();
                    editWords.setText("");
                })
                .addOnFailureListener(e -> {
                    Log.e("ManageQuizActivity", "Failed to add question: " + e.getMessage(), e);
                    Toast.makeText(this, "Gagal menambah soal: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showEditDeleteDialog(String key) {
        List<String> words = idToWordsMap.get(key);
        if (words == null) {
            Toast.makeText(this, "Words not found for key: " + key, Toast.LENGTH_SHORT).show();
            return;
        }

        final EditText editInput = new EditText(this);
        editInput.setText(String.join(" ", words));

        new AlertDialog.Builder(this)
                .setTitle("Update / deleted question")
                .setView(editInput)
                .setPositiveButton("Update", (dialog, which) -> {
                    String updated = editInput.getText().toString().trim();
                    if (!updated.isEmpty()) {
                        List<String> newWords = Arrays.asList(updated.split("\\s+"));
                        quizRef.child(key).child("words").setValue(newWords)
                                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Question updated succesfully!", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e -> {
                                    Log.e("ManageQuizActivity", "Failed to update question: " + e.getMessage(), e);
                                    Toast.makeText(this, "Gagal memperbarui soal: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    }
                })
                .setNegativeButton("Delete", (dialog, which) -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Confirm Delete")
                            .setMessage("Are you sure you want to delete this question?")
                            .setPositiveButton("Yes", (d, w) -> {
                                quizRef.child(key).removeValue()
                                        .addOnSuccessListener(aVoid -> Toast.makeText(this, "Question deleted successfully!", Toast.LENGTH_SHORT).show())
                                        .addOnFailureListener(e -> {
                                            Log.e("ManageQuizActivity", "Failed to delete question: " + e.getMessage(), e);
                                            Toast.makeText(this, "Gagal menghapus soal: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        });
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                })
                .setNeutralButton("Cancel", null)
                .show();
    }

    public void loadQuestionsForQuiz(final QuizCallback callback) {
        if (quizRef == null) {
            Toast.makeText(this, "Firebase Database reference is null.", Toast.LENGTH_SHORT).show();
            callback.onQuestionsLoaded(null);
            return;
        }

        quizRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    List<Map<String, Object>> allQuestions = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        List<String> words = new ArrayList<>();
                        for (DataSnapshot wordSnap : child.child("words").getChildren()) {
                            String word = wordSnap.getValue(String.class);
                            if (word != null) {
                                words.add(word);
                            }
                        }
                        Map<String, Object> question = new HashMap<>();
                        question.put("key", child.getKey());
                        question.put("words", words);
                        allQuestions.add(question);
                    }

                    Collections.shuffle(allQuestions);
                    List<Map<String, Object>> selectedQuestions = allQuestions.subList(0, Math.min(15, allQuestions.size()));
                    callback.onQuestionsLoaded(selectedQuestions);
                } catch (Exception e) {
                    Log.e("ManageQuizActivity", "Error loading questions for quiz: " + e.getMessage(), e);
                    Toast.makeText(ManageQuizActivity.this, "Failed to load quiz questions: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    callback.onQuestionsLoaded(null);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("ManageQuizActivity", "DatabaseError: " + error.getMessage());
                Toast.makeText(ManageQuizActivity.this, "Failed to load quiz questions (Database Error): " + error.getMessage(), Toast.LENGTH_SHORT).show();
                callback.onQuestionsLoaded(null);
            }
        });
    }

    public interface QuizCallback {
        void onQuestionsLoaded(List<Map<String, Object>> questions);
    }

    public void displayQuiz(List<Map<String, Object>> questions) {
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        if (recyclerView != null && questions != null && !questions.isEmpty()) {
            List<String> words = (List<String>) questions.get(0).get("words");
            Collections.shuffle(words);

            WordAdapter adapter = new WordAdapter(this, words);
            recyclerView.setAdapter(adapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

            ItemTouchHelper.Callback callback = new SimpleItemTouchHelperCallback(adapter);
            ItemTouchHelper touchHelper = new ItemTouchHelper(callback);
            touchHelper.attachToRecyclerView(recyclerView);
        } else {
            Toast.makeText(this, "Gagal menampilkan kuis", Toast.LENGTH_SHORT).show();
        }
    }

    public static class WordAdapter extends RecyclerView.Adapter<WordAdapter.WordViewHolder> {

        private List<String> words;
        private Context context;

        public WordAdapter(Context context, List<String> words) {
            this.context = context;
            this.words = words;
        }

        @NonNull
        @Override
        public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.question_item, parent, false);
            return new WordViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {
            holder.wordTextView.setText(words.get(position));
        }

        @Override
        public int getItemCount() {
            return words.size();
        }

        public void onItemMove(int fromPosition, int toPosition) {
            String word = words.remove(fromPosition);
            words.add(toPosition, word);
            notifyItemMoved(fromPosition, toPosition);
        }

        public List<String> getWords() {
            return words;
        }

        public static class WordViewHolder extends RecyclerView.ViewHolder {
            TextView wordTextView;

            public WordViewHolder(@NonNull View itemView) {
                super(itemView);
                wordTextView = itemView.findViewById(R.id.wordBankLayout);
            }
        }
    }

    public static class SimpleItemTouchHelperCallback extends ItemTouchHelper.Callback {

        private final WordAdapter mAdapter;

        public SimpleItemTouchHelperCallback(WordAdapter adapter) {
            mAdapter = adapter;
        }

        @Override
        public boolean isLongPressDragEnabled() {
            return true;
        }

        @Override
        public boolean isItemViewSwipeEnabled() {
            return false;
        }

        @Override
        public int getMovementFlags(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
            int dragFlags = ItemTouchHelper.UP | ItemTouchHelper.DOWN | ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT;
            return makeMovementFlags(dragFlags, 0);
        }

        @Override
        public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder,
                              RecyclerView.ViewHolder target) {
            mAdapter.onItemMove(viewHolder.getAdapterPosition(), target.getAdapterPosition());
            return true;
        }

        @Override
        public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
            // Tidak digunakan
        }
    }

    // ✅ Custom Adapter with auto-numbering
    private class QuestionAdapter extends ArrayAdapter<Map<String, Object>> {

        public QuestionAdapter(Context context, List<Map<String, Object>> questions) {
            super(context, android.R.layout.simple_list_item_1, questions);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
            }

            Map<String, Object> question = getItem(position);
            TextView textView = convertView.findViewById(android.R.id.text1);
            textView.setText((position + 1) + ". " + question.get("question")); // 🔢 Tambahkan nomor otomatis

            return convertView;
        }
    }
}
