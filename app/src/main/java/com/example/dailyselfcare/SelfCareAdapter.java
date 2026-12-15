package com.example.dailyselfcare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SelfCareAdapter extends RecyclerView.Adapter<SelfCareAdapter.EntryViewHolder> {

    public interface OnEntryClickListener {
        void onEntryClick(SelfCareEntry entry);
    }

    private final List<SelfCareEntry> entryList = new ArrayList<>();
    private final OnEntryClickListener listener;

    public SelfCareAdapter(OnEntryClickListener listener) {
        this.listener = listener;
    }

    public void setEntries(List<SelfCareEntry> entries) {
        entryList.clear();
        if (entries != null) {
            entryList.addAll(entries);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.layout_item_entry, parent, false);
        return new EntryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        SelfCareEntry entry = entryList.get(position);
        holder.tvEntryTitle.setText(entry.getTitle());

        String note = entry.getNote();
        if (note == null || note.trim().isEmpty()) {
            holder.tvEntryNote.setText("No extra reflection note added.");
        } else {
            holder.tvEntryNote.setText(note);
        }

        holder.tvEntryDate.setText(entry.getFormattedDate());

        if (entry.isCompleted()) {
            holder.tvEntryStatus.setText("Completed");
            holder.tvEntryStatus.setBackgroundResource(R.drawable.bg_pill_green);
        } else {
            holder.tvEntryStatus.setText("Pending");
            holder.tvEntryStatus.setBackgroundResource(R.drawable.bg_pill_pink);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEntryClick(entry);
            }
        });
    }

    @Override
    public int getItemCount() {
        return entryList.size();
    }

    static class EntryViewHolder extends RecyclerView.ViewHolder {
        TextView tvEntryTitle;
        TextView tvEntryNote;
        TextView tvEntryDate;
        TextView tvEntryStatus;

        EntryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEntryTitle = itemView.findViewById(R.id.tvEntryTitle);
            tvEntryNote = itemView.findViewById(R.id.tvEntryNote);
            tvEntryDate = itemView.findViewById(R.id.tvEntryDate);
            tvEntryStatus = itemView.findViewById(R.id.tvEntryStatus);
        }
    }
}