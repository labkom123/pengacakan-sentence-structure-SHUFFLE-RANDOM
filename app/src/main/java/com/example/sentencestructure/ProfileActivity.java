package com.example.sentencestructure;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ProfileActivity extends AppCompatActivity {

    private TextView txtName, txtEmail, txtClass;
    private ImageButton btnBack;
    private Button btnChangePassword;

    private static final String TAG = "ProfileActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);
        txtClass = findViewById(R.id.txtClass);
        btnBack = findViewById(R.id.btnBack);
        btnChangePassword = findViewById(R.id.btnChangePassword);

        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();

        if (firebaseUser != null) {
            String uid = firebaseUser.getUid();

            DatabaseReference userRef = FirebaseDatabase.getInstance("https://sentencestructure123-default-rtdb.asia-southeast1.firebasedatabase.app/")
                    .getReference("users")
                    .child(uid);

            userRef.get().addOnSuccessListener(snapshot -> {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    String role = snapshot.child("role").getValue(String.class);
                    String userClass = snapshot.child("kelas").getValue(String.class);

                    if ("admin".equalsIgnoreCase(role)) {
                        if (name == null || name.trim().isEmpty() || name.equalsIgnoreCase("anonymous")) {
                            name = "Admin";
                        }
                        txtClass.setVisibility(TextView.GONE);
                    }

                    txtName.setText(name != null ? "Name: " + name : "Name: Tidak diketahui");
                    txtEmail.setText(email != null ? "Email: " + email : "Email: Tidak tersedia");

                    if ("student".equalsIgnoreCase(role)) {
                        txtClass.setVisibility(TextView.VISIBLE);
                        if (userClass != null && !userClass.trim().isEmpty()) {
                            txtClass.setText("Kelas: " + userClass);
                        } else {
                            txtClass.setText("Kelas: Belum diatur");
                        }
                    }

                } else {
                    Toast.makeText(this, "Data profil tidak ditemukan", Toast.LENGTH_SHORT).show();
                    txtName.setText("Name: Tidak tersedia");
                    txtEmail.setText("Email: Tidak tersedia");
                    txtClass.setVisibility(TextView.GONE);
                }
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Gagal memuat profil", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Database Error", e);
                txtName.setText("Name: Tidak tersedia");
                txtEmail.setText("Email: Tidak tersedia");
                txtClass.setVisibility(TextView.GONE);
            });

        } else {
            Toast.makeText(this, "Pengguna belum login", Toast.LENGTH_SHORT).show();
            txtName.setText("Name: Tidak tersedia");
            txtEmail.setText("Email: Tidak tersedia");
            txtClass.setVisibility(TextView.GONE);
        }

        btnBack.setOnClickListener(v -> finish());

        btnChangePassword.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChangePasswordActivity.class);
            startActivity(intent);
        });
    }
}
