package com.example.dailyselfcare;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dailyselfcare.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "self_care_prefs";
    public static final String KEY_LOGGED_IN = "is_logged_in";
    public static final String KEY_USER_EMAIL = "user_email";

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (prefs.getBoolean(KEY_LOGGED_IN, false)) {
            openMainActivity();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String savedEmail = prefs.getString(KEY_USER_EMAIL, "");
        if (!savedEmail.isEmpty()) {
            binding.etLoginEmail.setText(savedEmail);
        }

        binding.btnLogin.setOnClickListener(v -> attemptLogin(prefs));
        binding.btnQuickDemo.setOnClickListener(v -> quickDemoLogin(prefs));
    }

    private void attemptLogin(SharedPreferences prefs) {
        String email = binding.etLoginEmail.getText().toString().trim();
        String password = binding.etLoginPassword.getText().toString().trim();

        if (email.isEmpty()) {
            binding.etLoginEmail.setError("Please enter your email or username");
            binding.etLoginEmail.requestFocus();
            return;
        }

        if (password.length() < 4) {
            binding.etLoginPassword.setError("Password must be at least 4 characters");
            binding.etLoginPassword.requestFocus();
            return;
        }

        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USER_EMAIL, email)
                .apply();

        Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show();
        openMainActivity();
    }

    private void quickDemoLogin(SharedPreferences prefs) {
        String demoEmail = "demo@dailyselfcare.app";
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USER_EMAIL, demoEmail)
                .apply();

        Toast.makeText(this, "Signed in with demo account", Toast.LENGTH_SHORT).show();
        openMainActivity();
    }

    private void openMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}