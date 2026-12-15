package com.example.dailyselfcare;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dailyselfcare.databinding.ActivityAddEntryBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEntryActivity extends AppCompatActivity {

    private ActivityAddEntryBinding binding;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEntryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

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

        SelfCareEntry newEntry = new SelfCareEntry(
                title,
                note,
                System.currentTimeMillis(),
                false
        );

        executorService.execute(() -> {
            AppDatabase.getInstance(getApplicationContext())
                    .selfCareDao()
                    .insertEntry(newEntry);

            runOnUiThread(() -> {
                Toast.makeText(this, "Entry saved", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}