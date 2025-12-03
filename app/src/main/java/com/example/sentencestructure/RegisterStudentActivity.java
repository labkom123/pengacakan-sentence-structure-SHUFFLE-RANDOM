package com.example.sentencestructure;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class RegisterStudentActivity extends AppCompatActivity {

    private EditText nameEditText, emailEditText, passwordEditText, confirmPasswordEditText;
    private Spinner classSpinner;
    private Button registerButton;
    private ImageView backIcon;

    private FirebaseAuth mAuth;
    private DatabaseReference userRef;

    private static final String TAG = "RegisterStudentActivity";
    private static final String DATABASE_URL = "https://sentencestructure123-default-rtdb.asia-southeast1.firebasedatabase.app/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_student);

        // Inisialisasi Firebase
        FirebaseApp.initializeApp(this);
        mAuth = FirebaseAuth.getInstance();
        userRef = FirebaseDatabase.getInstance(DATABASE_URL).getReference("users");

        // Inisialisasi view
        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        classSpinner = findViewById(R.id.classSpinner);
        registerButton = findViewById(R.id.registerButton);
        backIcon = findViewById(R.id.backIcon);

        // Set adapter untuk spinner kelas
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.class_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        classSpinner.setAdapter(adapter);

        // Tombol kembali (ikon)
        backIcon.setOnClickListener(v -> navigateBack());

        // Tombol daftar
        registerButton.setOnClickListener(v -> registerStudent());
    }

    private void registerStudent() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();
        String kelas = classSpinner.getSelectedItem().toString();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Password tidak cocok", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        // Proses registrasi Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            String uid = firebaseUser.getUid();
                            Log.d(TAG, "Siswa UID: " + uid);

                            // Data siswa disimpan sebagai HashMap agar fleksibel
                            Map<String, Object> studentMap = new HashMap<>();
                            studentMap.put("uid", uid);
                            studentMap.put("name", name);
                            studentMap.put("email", email);
                            studentMap.put("kelas", kelas);
                            studentMap.put("level", "Level 1");
                            studentMap.put("role", "student");

                            userRef.child(uid).setValue(studentMap)
                                    .addOnCompleteListener(dbTask -> {
                                        if (dbTask.isSuccessful()) {
                                            Toast.makeText(RegisterStudentActivity.this, "Registrasi siswa berhasil", Toast.LENGTH_SHORT).show();
                                            startActivity(new Intent(RegisterStudentActivity.this, LoginActivity.class));
                                            finish();
                                        } else {
                                            Log.e(TAG, "Gagal menyimpan data siswa", dbTask.getException());
                                            Toast.makeText(RegisterStudentActivity.this, "Gagal menyimpan data: " + dbTask.getException().getMessage(), Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        }
                    } else {
                        Log.e(TAG, "Registrasi siswa gagal", task.getException());
                        Toast.makeText(RegisterStudentActivity.this, "Registrasi gagal: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void navigateBack() {
        Intent intent = new Intent(RegisterStudentActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        navigateBack();
    }
}
