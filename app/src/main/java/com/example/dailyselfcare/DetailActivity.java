package com.example.dailyselfcare;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dailyselfcare.databinding.ActivityDetailBinding;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_ENTRY_ID = "extra_entry_id";

    private ActivityDetailBinding binding;
    private SelfCareEntry currentEntry;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        int entryId = getIntent().getIntExtra(EXTRA_ENTRY_ID, -1);
        if (entryId == -1) {
            Toast.makeText(this, "Entry not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadEntry(entryId);

        binding.btnToggleStatus.setOnClickListener(v -> toggleCompletion());
        binding.btnDeleteEntry.setOnClickListener(v -> deleteEntry());
    }

    private void loadEntry(int entryId) {
        executorService.execute(() -> {
            SelfCareEntry entry = AppDatabase.getInstance(getApplicationContext())
                    .selfCareDao()
                    .getEntryById(entryId);

            runOnUiThread(() -> {
                if (entry == null) {
                    Toast.makeText(this, "Entry not found in database", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                currentEntry = entry;
                renderEntryDetails();
            });
        });
    }

    private void renderEntryDetails() {
        binding.tvDetailTitle.setText(currentEntry.getTitle());
        binding.tvDetailDate.setText(currentEntry.getFormattedDate());

        String note = currentEntry.getNote();
        if (note == null || note.trim().isEmpty()) {
            binding.tvDetailNote.setText("No reflection note was added for this entry.");
        } else {
            binding.tvDetailNote.setText(note);
        }

        if (currentEntry.isCompleted()) {
            binding.tvDetailStatus.setText("Completed");
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_pill_green);
            binding.btnToggleStatus.setText("Mark as Pending");
        } else {
            binding.tvDetailStatus.setText("Pending");
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_pill_pink);
            binding.btnToggleStatus.setText("Mark as Completed");
        }
    }

    private void toggleCompletion() {
        if (currentEntry == null) {
            return;
        }
        currentEntry.setCompleted(!currentEntry.isCompleted());
        binding.btnToggleStatus.setEnabled(false);

        executorService.execute(() -> {
            AppDatabase.getInstance(getApplicationContext())
                    .selfCareDao()
                    .updateEntry(currentEntry);

            runOnUiThread(() -> {
                binding.btnToggleStatus.setEnabled(true);
                renderEntryDetails();
                Toast.makeText(this, "Status updated", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void deleteEntry() {
        if (currentEntry == null) {
            return;
        }
        binding.btnDeleteEntry.setEnabled(false);

        executorService.execute(() -> {
            AppDatabase.getInstance(getApplicationContext())
                    .selfCareDao()
                    .deleteEntry(currentEntry);

            runOnUiThread(() -> {
                Toast.makeText(this, "Entry deleted", Toast.LENGTH_SHORT).show();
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