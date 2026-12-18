package com.example.dailyselfcare;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "DailySelfCarePrefs";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_LOGGED_IN = "is_logged_in";

    private EditText etLoginEmail, etLoginPassword;
    private Button btnLogin, btnQuickDemo;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Firebase Auth initialize karein
        mAuth = FirebaseAuth.getInstance();

        // Agar user pehle se logged in hai to seedha MainActivity par bhej dein
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            goToMainActivity();
            return;
        }

        // Exact IDs from activity_login.xml
        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnQuickDemo = findViewById(R.id.btnQuickDemo);

        btnLogin.setOnClickListener(v -> loginOrRegisterUser());

        // Quick Demo button seedha MainActivity kholega
        btnQuickDemo.setOnClickListener(v -> {
            saveSession("Demo User", true);
            Toast.makeText(LoginActivity.this, "Welcome to Demo Mode!", Toast.LENGTH_SHORT).show();
            goToMainActivity();
        });
    }

    private void loginOrRegisterUser() {
        String email = etLoginEmail.getText().toString().trim();
        String password = etLoginPassword.getText().toString().trim();

        if (!validateInputs(email, password)) {
            return;
        }

        // Pehle Login try karein
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        saveSession(email, true);
                        Toast.makeText(LoginActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                        goToMainActivity();
                    } else if (task.getException() instanceof FirebaseAuthInvalidUserException) {
                        // Agar user ka account nahi bana hua to automatically Sign Up kar dein
                        registerNewUser(email, password);
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Login failed";
                        Toast.makeText(LoginActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void registerNewUser(String email, String password) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        saveSession(email, true);
                        Toast.makeText(LoginActivity.this, "Account Created & Logged In!", Toast.LENGTH_SHORT).show();
                        goToMainActivity();
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Sign up failed";
                        Toast.makeText(LoginActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveSession(String email, boolean loggedIn) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putString(KEY_USER_EMAIL, email)
                .putBoolean(KEY_LOGGED_IN, loggedIn)
                .apply();
    }

    private boolean validateInputs(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            etLoginEmail.setError("Email is required");
            etLoginEmail.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            etLoginPassword.setError("Password is required");
            etLoginPassword.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            etLoginPassword.setError("Firebase requires at least 6 characters");
            etLoginPassword.requestFocus();
            return false;
        }
        return true;
    }

    private void goToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}