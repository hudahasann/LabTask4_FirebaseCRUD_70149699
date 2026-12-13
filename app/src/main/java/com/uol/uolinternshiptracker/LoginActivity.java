package com.uol.uolinternshiptracker;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "uol_tracker_prefs";
    private static final String KEY_SAVED_EMAIL = "saved_email";

    private TextInputEditText etEmail, etPassword;
    private CheckBox cbRemember;
    private FirebaseAuth mAuth;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null) {
            goToMain();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        MaterialButton btnLogin = findViewById(R.id.btnLogin);
        TextView tvCreate = findViewById(R.id.tvCreate);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedEmail = prefs.getString(KEY_SAVED_EMAIL, "");
        if (!savedEmail.isEmpty()) {
            etEmail.setText(savedEmail);
            cbRemember.setChecked(true);
        }

        btnLogin.setOnClickListener(v -> handleAuth(false));
        tvCreate.setOnClickListener(v -> handleAuth(true));
    }

    private void handleAuth(boolean isRegister) {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("At least 6 characters");
            etPassword.requestFocus();
            return;
        }

        if (cbRemember.isChecked()) {
            prefs.edit().putString(KEY_SAVED_EMAIL, email).apply();
        } else {
            prefs.edit().remove(KEY_SAVED_EMAIL).apply();
        }

        if (isRegister) {
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        Toast.makeText(this, "Account created!", Toast.LENGTH_SHORT).show();
                        goToMain();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Sign up failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        } else {
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> goToMain())
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
