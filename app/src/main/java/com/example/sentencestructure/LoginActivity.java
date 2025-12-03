package com.example.sentencestructure;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;

    private TextInputEditText emailEditText, passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        Button loginButton = findViewById(R.id.loginButton);
        TextView registerTextView = findViewById(R.id.registerTextView);
        ImageView backIcon = findViewById(R.id.backIcon);

        // Sembunyikan teks register
        registerTextView.setVisibility(View.GONE);

        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance("https://sentencestructure123-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users");

        loginButton.setOnClickListener(v -> loginUser());

        // Jika ingin mengaktifkan kembali menu daftar, tinggal aktifkan ini:
        // registerTextView.setOnClickListener(v -> showRegisterOptions());

        backIcon.setOnClickListener(v -> finishAffinity());
    }

    private void showRegisterOptions() {
        String[] roles = {"Daftar sebagai Siswa", "Daftar sebagai Admin"};
        new AlertDialog.Builder(this)
                .setTitle("Pilih jenis pengguna")
                .setItems(roles, (dialog, which) -> {
                    if (which == 0) {
                        startActivity(new Intent(LoginActivity.this, RegisterStudentActivity.class));
                    } else {
                        startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
                    }
                })
                .show();
    }

    private void loginUser() {
        String email = emailEditText.getText() != null ? emailEditText.getText().toString().trim() : "";
        String password = passwordEditText.getText() != null ? passwordEditText.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Email dan password wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            checkUserRoleAndRedirect(firebaseUser.getUid());
                        }
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Terjadi kesalahan saat login";
                        Toast.makeText(this, "Login gagal: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkUserRoleAndRedirect(String uid) {
        dbRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Toast.makeText(LoginActivity.this, "Data pengguna tidak ditemukan", Toast.LENGTH_SHORT).show();
                    return;
                }

                String role = snapshot.child("role").getValue(String.class);
                if (role == null || role.isEmpty()) {
                    Toast.makeText(LoginActivity.this, "Role belum diatur, hubungi admin", Toast.LENGTH_SHORT).show();
                    return;
                }

                role = role.toLowerCase();
                saveUserRole(role);

                switch (role) {
                    case "student":
                    case "siswa":
                        startActivity(new Intent(LoginActivity.this, StudentDashboardActivity.class));
                        break;

                    case "admin":
                    case "guru":
                    case "teacher":
                        Intent adminIntent = new Intent(LoginActivity.this, DashboardActivity.class);
                        adminIntent.putExtra("user_role", role);
                        startActivity(adminIntent);
                        break;

                    default:
                        Toast.makeText(LoginActivity.this, "Role tidak dikenali: " + role, Toast.LENGTH_SHORT).show();
                        return;
                }

                finish();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Gagal memuat role: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveUserRole(String role) {
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        prefs.edit().putString("user_role", role).apply();
    }

    @Override
    public void onBackPressed() {
        finishAffinity();
    }
}
