package com.example.dailyselfcare;
// Wedora Home Dashboard: handles countdown, progress cards, and navigation.

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.dailyselfcare.databinding.ActivityMainBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private SelfCareAdapter adapter;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        String email;
        if (currentUser != null && currentUser.getEmail() != null && !currentUser.getEmail().isEmpty()) {
            email = currentUser.getEmail();
        } else {
            email = prefs.getString(LoginActivity.KEY_USER_EMAIL, "Demo User");
        }

        binding.tvHeaderSubtitle.setText("Signed in as " + email);

        binding.btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            prefs.edit()
                    .putBoolean(LoginActivity.KEY_LOGGED_IN, false)
                    .remove(LoginActivity.KEY_USER_EMAIL)
                    .apply();

            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        adapter = new SelfCareAdapter(entry -> {
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_ENTRY_ID, entry.getId());
            startActivity(intent);
        });

        binding.rvSelfCareEntries.setLayoutManager(new LinearLayoutManager(this));
        binding.rvSelfCareEntries.setAdapter(adapter);

        binding.fabAddEntry.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEntryActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEntries();
    }

    private void loadEntries() {
        executorService.execute(() -> {
            List<SelfCareEntry> entries = AppDatabase.getInstance(getApplicationContext())
                    .selfCareDao()
                    .getAllEntries();

            int total = entries == null ? 0 : entries.size();
            int completed = 0;
            if (entries != null) {
                for (SelfCareEntry item : entries) {
                    if (item.isCompleted()) {
                        completed++;
                    }
                }
            }
            final int finalTotal = total;
            final int finalCompleted = completed;

            runOnUiThread(() -> {
                adapter.setEntries(entries);
                binding.tvProgressSummary.setText(finalCompleted + " of " + finalTotal + " completed");
                boolean isEmpty = finalTotal == 0;
                binding.tvEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                binding.rvSelfCareEntries.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}