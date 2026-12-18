package com.example.dailyselfcare;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dailyselfcare.databinding.ActivityAddEntryBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEntryActivity extends AppCompatActivity {

    private ActivityAddEntryBinding binding;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEntryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firestore = FirebaseFirestore.getInstance();

        binding.btnPresetHydrate.setOnClickListener(v -> {
            binding.etEntryTitle.setText("Drink 8 glasses of water");
            if (binding.etEntryNote.getText().toString().trim().isEmpty()) {
                binding.etEntryNote.setText("Stay refreshed and keep a bottle nearby.");
            }
        });

        binding.btnPresetWalk.setOnClickListener(v -> {
            binding.etEntryTitle.setText("15-minute outdoor walk");
            if (binding.etEntryNote.getText().toString().trim().isEmpty()) {
                binding.etEntryNote.setText("Step away from screens and breathe fresh air.");
            }
        });

        binding.btnPresetJournal.setOnClickListener(v -> {
            binding.etEntryTitle.setText("Gratitude journaling");
            if (binding.etEntryNote.getText().toString().trim().isEmpty()) {
                binding.etEntryNote.setText("Write down three things I am grateful for today.");
            }
        });

        binding.btnSaveEntry.setOnClickListener(v -> saveEntry());
    }

    private void saveEntry() {
        String title = binding.etEntryTitle.getText().toString().trim();
        String note = binding.etEntryNote.getText().toString().trim();

        if (title.isEmpty()) {
            binding.etEntryTitle.setError("Please enter a title");
            binding.etEntryTitle.requestFocus();
            return;
        }

        binding.btnSaveEntry.setEnabled(false);

        long now = System.currentTimeMillis();
        SelfCareEntry newEntry = new SelfCareEntry(title, note, now, false);

        executorService.execute(() -> {
            long localId = AppDatabase.getInstance(getApplicationContext())
                    .selfCareDao()
                    .insertEntry(newEntry);

            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser != null) {
                Map<String, Object> entryMap = new HashMap<>();
                entryMap.put("localId", localId);
                entryMap.put("title", title);
                entryMap.put("note", note);
                entryMap.put("timestamp", now);
                entryMap.put("completed", false);
                entryMap.put("userEmail", currentUser.getEmail());

                firestore.collection("users")
                        .document(currentUser.getUid())
                        .collection("entries")
                        .add(entryMap)
                        .addOnSuccessListener(docRef -> runOnUiThread(() -> {
                            Toast.makeText(this, "Saved to Room & Firestore", Toast.LENGTH_SHORT).show();
                            finish();
                        }))
                        .addOnFailureListener(e -> runOnUiThread(() -> {
                            Toast.makeText(this, "Firestore Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            finish();
                        }));
            } else {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Entry saved (Demo / Offline mode)", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}