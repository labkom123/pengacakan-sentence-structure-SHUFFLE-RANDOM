package com.example.sentencestructure;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.flexbox.FlexboxLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class QuizActivity extends AppCompatActivity {

    private FlexboxLayout wordBankLayout;
    private TextView textTimer, textLevel, answerTextView;
    private Button btnNext, btnReset;
    private ProgressBar progressBar;
    private ImageButton btnBack, btnInfo;

    private final List<String[]> questions = new ArrayList<>();
    private final List<Button> originalWordButtons = new ArrayList<>();
    private final List<String> selectedWords = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int correctAnswers = 0;

    private CountDownTimer timer;
    private static final long TIME_LIMIT = 30000;

    private MediaPlayer correctPlayer, wrongPlayer;

    private static final String DATABASE_URL = "https://sentencestructure123-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        initViews();
        setupListeners();
        selectQuizQuestions();
    }

    private void initViews() {
        wordBankLayout = findViewById(R.id.wordBankLayout);
        textTimer = findViewById(R.id.textTimer);
        textLevel = findViewById(R.id.textLevel);
        btnNext = findViewById(R.id.btnNext);
        btnReset = findViewById(R.id.btnReset);
        progressBar = findViewById(R.id.progressBar);
        btnBack = findViewById(R.id.btnBack);
        btnInfo = findViewById(R.id.btnInfo);
        answerTextView = findViewById(R.id.answerTextView);

        correctPlayer = MediaPlayer.create(this, R.raw.correct_sound);
        wrongPlayer = MediaPlayer.create(this, R.raw.wrong_sound);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentDashboardActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
            finish();
        });

        btnInfo.setOnClickListener(v -> new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Petunjuk Quiz")
                .setMessage("Susun kata-kata menjadi kalimat yang benar.\n\n• Klik kata untuk memindahkan.\n• Klik lagi untuk mengembalikan.\n• Reset untuk mengulang.\n• Waktu terbatas 30 detik.")
                .setPositiveButton("Mengerti", null)
                .show());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                btnBack.performClick();
            }
        });

        btnReset.setOnClickListener(v -> resetAnswer());
        btnNext.setOnClickListener(v -> {
            checkAnswer(true);
            loadQuestion();
        });
    }

    private void selectQuizQuestions() {
        DatabaseReference quizRef = FirebaseDatabase.getInstance(DATABASE_URL).getReference("sentence_structure_questions");
        quizRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                questions.clear();
                List<String[]> allQuestions = new ArrayList<>();

                for (DataSnapshot child : snapshot.getChildren()) {
                    List<String> words = new ArrayList<>();
                    for (DataSnapshot wordSnap : child.child("words").getChildren()) {
                        words.add(wordSnap.getValue(String.class));
                    }
                    if (!words.isEmpty()) {
                        allQuestions.add(words.toArray(new String[0]));
                    }
                }

                if (allQuestions.isEmpty()) {
                    Toast.makeText(QuizActivity.this, "Tidak ada soal tersedia", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                Set<Integer> selected = new HashSet<>();
                Random rand = new Random();

                while (selected.size() < Math.min(15, allQuestions.size())) {
                    selected.add(rand.nextInt(allQuestions.size()));
                }

                for (int index : selected) {
                    questions.add(allQuestions.get(index));
                }

                loadQuestion();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(QuizActivity.this, "Gagal memuat soal", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            goToScoreScreen();
            return;
        }

        wordBankLayout.removeAllViews();
        originalWordButtons.clear();
        selectedWords.clear();
        updateAnswerText();

        String[] words = questions.get(currentQuestionIndex);
        textLevel.setText(String.format(Locale.getDefault(), "%d of %d", currentQuestionIndex + 1, questions.size()));
        progressBar.setProgress((int) (((double) currentQuestionIndex / questions.size()) * 100));

        List<String> shuffledWords = new ArrayList<>(Arrays.asList(words));
        Collections.shuffle(shuffledWords);

        for (String word : shuffledWords) {
            Button chip = createWordChip(word);
            wordBankLayout.addView(chip);
            originalWordButtons.add(chip);
        }

        btnNext.setEnabled(true);
        startTimer();
    }

    private Button createWordChip(String word) {
        Button chip = new Button(this);
        chip.setText(word);
        chip.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        chip.setTextSize(word.length() > 6 ? 14f : 16f);
        chip.setBackgroundResource(R.drawable.word_chip_background);

        int margin = getResources().getDimensionPixelSize(R.dimen.word_chip_margin);
        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(
                FlexboxLayout.LayoutParams.WRAP_CONTENT,
                FlexboxLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(margin, margin, margin, margin);
        chip.setLayoutParams(params);

        chip.setOnClickListener(v -> handleChipClick(chip));

        return chip;
    }

    private void handleChipClick(Button chip) {
        String word = chip.getText().toString();
        ViewGroup parent = (ViewGroup) chip.getParent();
        if (parent != null) parent.removeView(chip);

        selectedWords.add(word);
        updateAnswerText();

        chip.setOnClickListener(v2 -> {
            selectedWords.remove(word);
            updateAnswerText();
            wordBankLayout.addView(chip);
            chip.setOnClickListener(v -> handleChipClick(chip));
        });
    }

    private void updateAnswerText() {
        String text = TextUtils.join(" ", selectedWords);
        answerTextView.setText(text);
    }

    private void startTimer() {
        if (timer != null) timer.cancel();

        timer = new CountDownTimer(TIME_LIMIT, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                textTimer.setText(String.format(Locale.getDefault(), "Time: %d s", millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                textTimer.setText("Time's up!");
                checkAnswer(false);
                loadQuestion();
            }
        }.start();
    }

    private void resetAnswer() {
        selectedWords.clear();
        updateAnswerText();
        wordBankLayout.removeAllViews();

        for (Button chip : originalWordButtons) {
            chip.setOnClickListener(v -> handleChipClick(chip));
            wordBankLayout.addView(chip);
        }

        startTimer();
    }

    private void checkAnswer(boolean showToastIfEmpty) {
        btnNext.setEnabled(false);
        if (timer != null) timer.cancel();

        String userAnswerStr = String.join(" ", selectedWords).trim().replaceAll("\\s+", " ");
        String correctAnswer = String.join(" ", questions.get(currentQuestionIndex)).trim();

        if (userAnswerStr.isEmpty() && showToastIfEmpty) {
            Toast.makeText(this, "Silakan susun kalimat terlebih dahulu!", Toast.LENGTH_SHORT).show();
            btnNext.setEnabled(true);
            return;
        }

        if (userAnswerStr.equalsIgnoreCase(correctAnswer)) {
            correctAnswers++;
            correctPlayer.start();
        } else {
            wrongPlayer.start();
        }

        currentQuestionIndex++;
    }

    private void goToScoreScreen() {
        int totalQuestions = questions.size();
        int scoreIn100Scale = Math.round((correctAnswers * 100f) / totalQuestions);
        saveScoreToFirebase(scoreIn100Scale);

        // Langsung ke halaman ScoreHistoryActivity tanpa ScoreActivity
        Intent intent = new Intent(this, ScoreHistoryActivity.class);
        startActivity(intent);
        finish();
    }

    private void saveScoreToFirebase(int scoreIn100Scale) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String uid = user.getUid();
        DatabaseReference dbRef = FirebaseDatabase.getInstance(DATABASE_URL).getReference();
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        dbRef.child("users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String name = snapshot.child("name").getValue(String.class);
                String kelas = snapshot.child("kelas").getValue(String.class);

                Map<String, Object> scoreData = new HashMap<>();
                scoreData.put("score", scoreIn100Scale);
                scoreData.put("timestamp", timestamp);

                dbRef.child("users").child(uid).child("score_history").push().setValue(scoreData);

                Map<String, Object> fullData = new HashMap<>(scoreData);
                fullData.put("name", name != null ? name : "Anonymous");
                fullData.put("kelas", kelas != null ? kelas : "-");
                fullData.put("uid", uid);

                dbRef.child("all_scores").push().setValue(fullData);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Log error opsional
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (correctPlayer != null) correctPlayer.release();
        if (wrongPlayer != null) wrongPlayer.release();
        if (timer != null) timer.cancel();
    }
}
