package com.example.wedora;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignupActivity extends AppCompatActivity {

    private TextInputEditText etSignupName, etSignupEmail, etSignupPassword;
    private MaterialButton btnSignup;
    private TextView tvGoToLogin;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etSignupName = findViewById(R.id.etSignupName);
        etSignupEmail = findViewById(R.id.etSignupEmail);
        etSignupPassword = findViewById(R.id.etSignupPassword);
        btnSignup = findViewById(R.id.btnSignup);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        btnSignup.setOnClickListener(v -> registerUser());
        tvGoToLogin.setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name = etSignupName.getText() != null ? etSignupName.getText().toString().trim() : "";
        String email = etSignupEmail.getText() != null ? etSignupEmail.getText().toString().trim() : "";
        String password = etSignupPassword.getText() != null ? etSignupPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            etSignupName.setError("Naam zaroori hai");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etSignupEmail.setError("Email zaroori hai");
            return;
        }
        if (password.length() < 6) {
            etSignupPassword.setError("Password kam az kam 6 characters ka ho");
            return;
        }

        btnSignup.setEnabled(false);
        btnSignup.setText("CREATING ACCOUNT...");

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    if (authResult.getUser() == null) return;
                    String uid = authResult.getUser().getUid();

                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("uid", uid);
                    userMap.put("fullName", name);
                    userMap.put("email", email);
                    userMap.put("createdAt", System.currentTimeMillis());

                    db.collection("users").document(uid)
                            .set(userMap)
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this, "Account created & saved to Firebase!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                btnSignup.setEnabled(true);
                                btnSignup.setText("REGISTER");
                                Toast.makeText(this, "Firestore error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    btnSignup.setEnabled(true);
                    btnSignup.setText("REGISTER");
                    Toast.makeText(this, "Signup failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}